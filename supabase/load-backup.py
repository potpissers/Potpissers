#!/usr/bin/env python3
"""Loads the data of a plain-SQL pg_dump backup into the LOCAL database, instead of the sample data.

    python supabase/load-backup.py <backup.sql> [--yes]

The local database is reset to the migrations without seed.sql, then the rows in the backup's COPY blocks are
inserted one at a time into the current tables. Nothing else in the backup (tables, functions, grants) is run.
Every row that is not loaded is counted on screen and written with its reason to supabase/.temp/backup-load-report.txt.

It only ever talks to the database container of this project's local Supabase stack, through the local Docker.
"""

import argparse
import json
import os
import re
import shutil
import subprocess
import sys
from pathlib import Path

SUPABASE_DIR = Path(__file__).resolve().parent
ROOT = SUPABASE_DIR.parent
REPORT = SUPABASE_DIR / ".temp" / "backup-load-report.txt"
# Filled by a migration. The migration's rows are kept, and references follow a row's name if its id differs.
LOOKUPS = {
    "chat_ranks": ["name"],
    "chat_types": ["name"],
    "attack_speeds": ["name"],
    "party_ranks": ["name"],
    "punishment_types": ["name"],
    "line_items": ["game_mode_name", "line_item_name"],
    "server_tips": ["tip_title"],
}
# Columns that hold a chat rank without a foreign key saying so.
UNDECLARED_REFERENCES = [
    ("user_data", "current_java_chat_prefix_id", "chat_ranks"),
    ("user_unlocked_chat_prefixes", "java_chat_prefix_id", "chat_ranks"),
]


def project_id():
    config = (SUPABASE_DIR / "config.toml").read_text(encoding="utf-8")
    return re.search(r'^project_id\s*=\s*"([^"]+)"', config, re.M)[1]


def run(command, **kwargs):
    result = subprocess.run(command, capture_output=True, **kwargs)
    if result.returncode != 0:
        sys.exit(f"{' '.join(command[:3])} failed:\n{result.stderr.decode('utf-8', 'replace')}")
    return result.stdout.decode("utf-8")


def require_local(container):
    host = os.environ.get("DOCKER_HOST") or run(
        ["docker", "context", "inspect", "--format", "{{.Endpoints.docker.Host}}"]).strip()
    if not host.startswith(("npipe://", "unix://")):
        sys.exit(f"Refusing to run: Docker points at {host}, which is not this machine.")
    label = run(["docker", "inspect", "--format",
                 '{{index .Config.Labels "com.supabase.cli.project"}}', container]).strip()
    if label != project_id():
        sys.exit(f"Refusing to run: {container} is not this project's local Supabase database.")


def psql(container, sql):
    return run(["docker", "exec", "-i", container, "psql", "-U", "postgres", "-d", "postgres",
                "-v", "ON_ERROR_STOP=1", "-qAt"], input=sql.encode("utf-8"))


def query(container, select):
    return json.loads(psql(container, f"SELECT COALESCE(json_agg(q), '[]') FROM ({select}) q;"))


def read_backup(path):
    """Returns {table: (columns, raw COPY lines)} and {sequence: value}."""
    tables, sequences, current = {}, {}, None
    with open(path, encoding="utf-8", newline="\n") as backup:
        for line in backup:
            line = line.removesuffix("\n")
            if current is not None:
                if line == "\\.":
                    current = None
                else:
                    current.append(line)
                continue
            copy = re.match(r"COPY public\.(\w+) \((.*)\) FROM stdin;", line)
            if copy:
                current = []
                tables[copy[1]] = ([column.strip().strip('"') for column in copy[2].split(",")], current)
                continue
            setval = re.match(r"SELECT pg_catalog\.setval\('public\.(\w+)', (\d+), (true|false)\);", line)
            if setval:
                sequences[setval[1]] = int(setval[2])
    if current is not None:
        sys.exit("The backup ends in the middle of a table.")
    if not tables:
        sys.exit("No COPY blocks found. A plain-SQL pg_dump backup is needed.")
    return tables, sequences


def ident(name):
    return '"' + name.replace('"', '""') + '"'


def literal(text):
    return "'" + str(text).replace("'", "''") + "'"


def describe_schema(container):
    columns = {}
    for row in query(container, """
            SELECT c.relname AS t, a.attname AS c, format_type(a.atttypid, a.atttypmod) AS type
            FROM pg_class c JOIN pg_attribute a ON a.attrelid = c.oid
            WHERE c.relnamespace = 'public'::regnamespace AND c.relkind = 'r' AND a.attnum > 0 AND NOT a.attisdropped
            ORDER BY c.relname, a.attnum"""):
        columns.setdefault(row["t"], {})[row["c"]] = row["type"]
    foreign_keys = query(container, """
            SELECT c.conrelid::regclass::text AS t, a.attname AS c, c.confrelid::regclass::text AS ref
            FROM pg_constraint c JOIN pg_attribute a ON a.attrelid = c.conrelid AND a.attnum = c.conkey[1]
            WHERE c.contype = 'f' AND c.connamespace = 'public'::regnamespace""")
    return columns, foreign_keys


def parents_first(tables, foreign_keys):
    ordered, seen = [], set()

    def visit(table):
        if table in seen:
            return
        seen.add(table)
        for key in foreign_keys:
            if key["t"] == table and key["ref"] != table:
                visit(key["ref"])
        ordered.append(table)

    for table in sorted(tables):
        visit(table)
    return ordered


def unescape(value):
    """Decodes one field of COPY text format."""
    if value == "\\N":
        return None
    escapes = {"b": "\b", "f": "\f", "n": "\n", "r": "\r", "t": "\t", "v": "\v"}
    return re.sub(r"\\(.)", lambda m: escapes.get(m[1], m[1]), value)


def compare_lookup(container, table, columns, lines, types):
    """Returns ({backup id: new id or None}, rows not loaded, number identical)."""
    new_rows = query(container, f"SELECT * FROM {ident(table)}")
    key = LOOKUPS[table]
    by_key = {tuple(str(row[k]) for k in key): row for row in new_rows}
    ids, problems, identical = {}, [], 0
    for line in lines:
        old = dict(zip(columns, map(unescape, line.split("\t"))))
        new = by_key.get(tuple(old.get(k) for k in key))

        def text(value):
            return None if value is None else {True: "t", False: "f"}[value] if isinstance(value, bool) else str(value)

        if "id" in old:
            ids[old["id"]] = None if new is None else str(new["id"])
        if new is None:
            problems.append((old, "not in the migration's lookup data"))
            continue
        different = [c for c in columns if c in types and c != "id" and old[c] != text(new[c])]
        if different:
            problems.append((old, "kept the migration's row, which differs in: " + ", ".join(different)))
        else:
            identical += 1
    return ids, problems, identical


def load_sql(table, columns, lines, types, remaps):
    """SQL that inserts each row on its own, so that one bad row is reported and the rest still load."""
    shared = [c for c in columns if c in types]
    source = f"_src_{table}"
    sql = [f"CREATE TEMP TABLE {source} ({', '.join(ident(c) + ' text' for c in columns)}, "
           f"_line integer GENERATED ALWAYS AS IDENTITY);",
           f"COPY {source} ({', '.join(map(ident, columns))}) FROM stdin;", *lines, "\\."]
    for column, mapping in remaps.items():
        changed = {old: new for old, new in mapping.items() if old != new}
        if column in shared and changed:
            # An id whose name no longer exists becomes -1, so it can never silently point at another row.
            cases = " ".join(f"WHEN {literal(old)} THEN {literal('-1' if new is None else new)}"
                             for old, new in changed.items())
            sql.append(f"UPDATE {source} SET {ident(column)} = CASE {ident(column)} {cases} "
                       f"ELSE {ident(column)} END;")
    values = ", ".join(f"s.{ident(c)}::{types[c]}" for c in shared)
    sql.append(f"""
DO $load$
DECLARE r record;
BEGIN
    FOR r IN SELECT * FROM {source} ORDER BY _line LOOP
        BEGIN
            INSERT INTO public.{ident(table)} ({', '.join(map(ident, shared))}) OVERRIDING SYSTEM VALUE
            SELECT {values} FROM {source} s WHERE s._line = r._line;
        EXCEPTION WHEN OTHERS THEN
            INSERT INTO _rejected VALUES ({literal(table)}, to_jsonb(r) - '_line', SQLERRM);
        END;
    END LOOP;
END
$load$;""")
    return "\n".join(sql)


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("backup", type=Path)
    parser.add_argument("--yes", action="store_true", help="do not ask before wiping the local database")
    args = parser.parse_args()
    if not args.backup.is_file():
        sys.exit(f"No such file: {args.backup}")

    container = f"supabase_db_{project_id()}"
    require_local(container)
    backup, sequences = read_backup(args.backup)

    if not args.yes and input("This wipes the LOCAL database. Continue? [y/N] ").strip().lower() != "y":
        sys.exit("Nothing changed.")
    supabase = shutil.which("supabase") or sys.exit("The Supabase CLI is not on PATH.")
    run([supabase, "db", "reset", "--local", "--no-seed"], cwd=ROOT)

    types, foreign_keys = describe_schema(container)
    not_loaded = {}  # table -> [(row, reason)]
    identical = {}
    lookup_ids = {}
    for table in LOOKUPS:
        if table in backup:
            columns, lines = backup[table]
            lookup_ids[table], not_loaded[table], identical[table] = compare_lookup(
                container, table, columns, lines, types[table])

    notes = []
    sql = ["BEGIN;", "CREATE TEMP TABLE _rejected (t text, row jsonb, reason text);"]
    loading = []
    for table in parents_first(types, foreign_keys):
        if table not in backup or table in LOOKUPS:
            continue
        columns, lines = backup[table]
        for column in columns:
            if column not in types[table]:
                index = columns.index(column)
                filled = sum(line.split("\t")[index] != "\\N" for line in lines)
                notes.append(f"{table}.{column} no longer exists: {filled} value(s) not loaded")
                for line in lines:
                    row = dict(zip(columns, map(unescape, line.split("\t"))))
                    if row[column] is not None:
                        notes.append(f"    dropped from row: {json.dumps(row)}")
        remaps = {k["c"]: lookup_ids[k["ref"]] for k in foreign_keys
                  if k["t"] == table and k["ref"] in lookup_ids}
        remaps.update({c: lookup_ids[ref] for t, c, ref in UNDECLARED_REFERENCES
                       if t == table and ref in lookup_ids})
        sql.append(load_sql(table, columns, lines, types[table], remaps))
        loading.append(table)
    for table, (columns, lines) in backup.items():
        if table not in types:
            not_loaded[table] = [(dict(zip(columns, map(unescape, line.split("\t")))), "the table no longer exists")
                                 for line in lines]

    # Identity columns and sequences continue after whatever is highest: the backup's value or a loaded id.
    for row in query(container, """
            SELECT c.relname AS t, a.attname AS c, s.relname AS seq
            FROM pg_depend d
                 JOIN pg_class s ON s.oid = d.objid AND s.relkind = 'S'
                 JOIN pg_class c ON c.oid = d.refobjid
                 JOIN pg_attribute a ON a.attrelid = c.oid AND a.attnum = d.refobjsubid
            WHERE c.relnamespace = 'public'::regnamespace"""):
        sql.append(f"SELECT setval('public.{row['seq']}', GREATEST({sequences.get(row['seq'], 0)}, "
                   f"(SELECT COALESCE(MAX({ident(row['c'])}), 0) FROM {ident(row['t'])}), 1));")
    # server_koths and server_arenas share a sequence that belongs to neither.
    sql.append(f"SELECT setval('public.server_arenas_sequence', GREATEST({sequences.get('server_arenas_sequence', 0)}, "
               "(SELECT COALESCE(MAX(id), 0) FROM server_koths), "
               "(SELECT COALESCE(MAX(id), 0) FROM server_arenas), 1));")

    counts = " UNION ALL ".join(f"SELECT {literal(t)} AS t, COUNT(*) AS n FROM public.{ident(t)}" for t in loading)
    sql.append("SELECT json_build_object("
               f"'loaded', (SELECT json_object_agg(t, n) FROM ({counts}) c), "
               "'rejected', (SELECT COALESCE(json_agg(r), '[]') FROM _rejected r), "
               "'expired_punishments', (SELECT COUNT(*) FROM user_current_punishments c JOIN user_punishments p "
               "ON p.id = c.punishment_id WHERE p.expiration <= NOW()), "
               "'expired_deathbans', (SELECT COUNT(*) FROM current_deathbans c JOIN deathbans d "
               "ON d.death_id = c.deathban_id WHERE d.expiration <= NOW()));")
    sql.append("COMMIT;")
    output = psql(container, "\n".join(sql))
    result = json.loads(output[output.index('{"loaded"'):])
    for rejected in result["rejected"]:
        not_loaded.setdefault(rejected["t"], []).append((rejected["row"], rejected["reason"]))

    print(f"\n{'table':38}{'backup':>8}{'loaded':>8}{'same':>8}{'not loaded':>12}")
    balanced = True
    for table, (_, lines) in sorted(backup.items()):
        loaded = result["loaded"].get(table, 0)
        same = identical.get(table, 0)
        missed = len(not_loaded.get(table, []))
        ok = len(lines) == loaded + same + missed
        balanced &= ok
        if lines:
            print(f"{table:38}{len(lines):8}{loaded:8}{same:8}{missed:12}{'' if ok else '  MISMATCH'}")
    total = sum(len(lines) for _, lines in backup.values())
    missed = sum(map(len, not_loaded.values()))
    print(f"\n{total} rows in the backup, {sum(result['loaded'].values())} loaded, "
          f"{sum(identical.values())} already there from the migrations, {missed} not loaded.")

    reasons = {}
    for table, rows in not_loaded.items():
        for _, reason in rows:
            reasons[(table, reason)] = reasons.get((table, reason), 0) + 1
    for (table, reason), count in sorted(reasons.items()):
        # Database messages can quote a row's values, so the screen only shows their first line.
        print(f"  {table}: {count} x {reason.splitlines()[0]}")
    for note in notes:
        if not note.startswith("    "):
            print(f"  {note}")
    for key, name in (("expired_punishments", "punishments"), ("expired_deathbans", "deathbans")):
        if result[key]:
            print(f"  {result[key]} current {name} have expired; the cleanup job removes them within a minute.")

    REPORT.parent.mkdir(exist_ok=True)
    with open(REPORT, "w", encoding="utf-8") as report:
        report.write("Rows and values from the backup that were not loaded. This holds player data.\n\n")
        for table, rows in sorted(not_loaded.items()):
            for row, reason in rows:
                report.write(f"{table}: {reason}\n    {json.dumps(row)}\n")
        report.writelines(note + "\n" for note in notes)
    print(f"Details: {REPORT}")
    if not balanced:
        sys.exit("The row counts do not add up.")


if __name__ == "__main__":
    main()
