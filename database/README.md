# Database

The schema is managed with [Flyway](https://documentation.red-gate.com/flyway) 11, on Postgres 17.

| Files | What they hold | How to change them |
|---|---|---|
| `migrations/V*.sql` | Tables, columns and indexes | Never edit one that has been applied. Add the next number, such as `V3__add_faction_motd.sql` |
| `migrations/functions/R__*.sql` | Functions and procedures | Edit in place. A changed file runs again on the next migrate |
| `migrations/R__lookup_data.sql` | Ranks, shop items, chat types, tips | Edit in place |
| `migrations/afterMigrate.sql` | Clears expired punishments and deathbans | Runs after every migrate |

To change a function's parameters or return type, or to remove it, also drop the old version in a new `V` file.
Function files run in name order, so a function can only use functions from its own file (above it) or an earlier file.

## Apply changes

Set `FLYWAY_URL` (such as `jdbc:postgresql://localhost:5432/potpissers`), `FLYWAY_USER` and `FLYWAY_PASSWORD`, then run this from the `database` folder:

    flyway migrate

Everything pending is applied in one transaction, so a failure changes nothing.

A database made with the old `main.sql` is upgraded by the same command. It is assumed to match the final `main.sql`,
so load that version (`git show 26dbaa3:database/main.sql`, with `other.sql` and `users.sql`) one last time first. Back up real data before upgrading.

## Test

    psql -v ON_ERROR_STOP=1 -f tests/queries.sql
