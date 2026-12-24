# Database

Postgres 17, run by [Supabase](https://supabase.com/docs/guides/local-development). The apps connect straight to
Postgres; the Data API is not used.

| Files | What they hold |
|---|---|
| `migrations/` | Tables, functions, lookup data (ranks, shop items, chat types, tips), the cleanup job, access rules |
| `load-backup.py` | Loads a backup's data into the local database |
| `tests/queries.sql` | Query tests. Every test rolls back |
| `generate-code.sh` | Regenerates the Java database code, see the [README](../README.md#database-code) |

## Change the schema

Never edit a migration that has been applied anywhere. Add one with `supabase migration new <name>`, then run
`supabase db reset` to build the local database from scratch. A function is changed by a new migration holding its
`CREATE OR REPLACE`. To change a function's parameters or return type, drop the old one in the same migration.

After adding a migration, run `./supabase/generate-code.sh` and commit the result: see
[Database code](../README.md#database-code).

New tables, sequences and functions get no access for `anon`, `authenticated` or `PUBLIC`.

## Run locally

Needs Docker and the Supabase CLI. From the repository root:

    supabase start        # the first time, builds the database from the migrations
    supabase db reset     # back to that state
    supabase stop

The [website demo](../README.md#website-demo) uses this same local database and **deletes it** when it starts and when it
closes. Don't keep anything in it that you want while using the demo.

The database is at `postgresql://postgres:postgres@127.0.0.1:56322/postgres` and Studio at
<http://127.0.0.1:56323>. The ports differ from Supabase's defaults so that other local projects can keep running.

Test it (no local `psql` needed):

    docker exec -i supabase_db_potpissers psql -U postgres -v ON_ERROR_STOP=1 < supabase/tests/queries.sql

In PowerShell, which has no `<`:

    Get-Content -Raw supabase/tests/queries.sql | docker exec -i supabase_db_potpissers psql -U postgres -v ON_ERROR_STOP=1

## Load a backup

Needs Python 3 and a running local database. It **wipes the local database**, rebuilds it,
and loads the data of a plain-SQL `pg_dump` file:

    python supabase/load-backup.py path/to/backup.sql

Old table layouts are accepted: only data is loaded, row by row. Rows that don't fit are counted on screen and listed
with the reason in `supabase/.temp/backup-load-report.txt`. Where the backup's lookup data differs from the
migrations', the migrations win. It only works on this project's local database container.

Never commit a backup or the report: both hold player data.

## Production

Production gets the migrations only. It has not been tried yet.

1. Create a project with Postgres 17.
2. In the dashboard, turn the Data API off (Integrations > Data API > Enable Data API).
3. In the dashboard, turn on "Enforce SSL" (Database settings).
4. Apply the migrations.

       supabase link --project-ref <ref>
       supabase db push

5. Set up the environment variables from `.env.production.example`.

The security advisor will report that row level security is off. The Data API is off and its roles have no access,
so nothing reaches the tables that way. Don't turn the Data API back on without adding policies first.

Each game server and the proxy keeps a pool of up to 10 connections, and the website its own. Check that the
session pooler's pool size (Database settings) covers everything that runs at once.

## Scheduled cleanup

The `delete-expired` job ([pg_cron](https://github.com/citusdata/pg_cron)) removes expired punishments and
deathbans from the "current" tables every minute. Its runs are logged in `cron.job_run_details`, which grows until
you delete old rows.
