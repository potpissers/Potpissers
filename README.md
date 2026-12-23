# Potpissers

A retired Minecraft PvP network: its game plugins, proxy, website, server configs and database.

| Folder | What it holds |
|---|---|
| `plugins/hub`, `kollusion`, `minez`, `cubecore`, `hcf` | The five game modes (Paper 1.21.4) |
| `plugins/core`, `core-cubecore`, `core-kollusion` | Sources compiled into those modes |
| `plugins/labymod` | A LabyMod server API plugin |
| `proxy/` | Velocity proxy plugin |
| `web/` | The website, in Go |
| `servers/` | Server configs and start scripts, see [servers/README.md](servers/README.md) |
| `supabase/` | The database, see [supabase/README.md](supabase/README.md) |
| `docs/` | Old design notes |

Bugs that are known and not fixed are in [KNOWN_BUGS.md](KNOWN_BUGS.md).

## Build

Java 21 (`JAVA_HOME`), then:

    ./gradlew assemble

The jars are in `plugins/<mode>/build/libs/` and `proxy/build/libs/`.

The website needs Go 1.24 or newer:

    cd web
    go build .

## Local showcase

Needs Docker, the [Supabase CLI](https://supabase.com/docs/guides/local-development/cli/getting-started), Java 21,
Go and Bash. Run these from the repository root.

1. Copy `.env.local.example` to `.env.local`.
2. Start the database. It comes with made-up sample players, factions and stats:

       supabase start

   To use the data of a backup instead (needs Python 3, and wipes the local database):

       python supabase/load-backup.py path/to/backup.sql

3. Website, then open <http://127.0.0.1:8080>:

       cd web
       set -a; . ../.env.local; set +a
       go build . && ./Potpissers-web

4. Minecraft servers. First put the three server jars in place as [servers/README.md](servers/README.md) describes.
   The scripts download the other jars, and `start.sh` accepts the [Minecraft EULA](https://aka.ms/MinecraftEULA)
   for you.

       ./servers/velocity/startup.sh     # the proxy
       ./servers/start.sh hub            # and each mode you want, each in its own terminal

   Connect to `127.0.0.1` with Minecraft. The proxy checks your Mojang account, and each server's whitelist is on.

Without Square or Reddit credentials the website runs with donations and Reddit posts off. Reading Discord messages
is switched off in the code. New players' names are looked up at Mojang by UUID, so sample players show as UUIDs.

## Production

The database is a hosted Supabase project: see [supabase/README.md](supabase/README.md#production). It has not been
tried yet. Each program then reads the variables in `.env.production.example`. `ENV_FILE=.env.production` makes the
server scripts use that file (give its full path); load it into the shell for the website, as above.

## Environment variables

| Variable | Used by |
|---|---|
| `JAVA_POSTGRES_CONNECTION_STRING` | Game servers (JDBC URL) |
| `POSTGRES_JDBC_URL` | Proxy (JDBC URL) |
| `POSTGRES_CONNECTION_STRING` | Website (Postgres URL) |
| `JAVA_AES_IP_REFERRAL_IP_KEY` | Game servers and proxy |
| `JAVA_AES_IP_REFERRAL_REFERRER_KEY`, `JAVA_AES_CURRENT_PUNISHMENTS_IP_KEY`, `JAVA_AES_CURRENT_DEATHBANS_IP_KEY`, `JAVA_AES_CURRENT_BANDITS_IP_KEY` | Game servers |
| `WEB_ADDRESS` | Website listen address, `127.0.0.1:8080` if unset |
| `TLS_CERT_FILE`, `TLS_KEY_FILE` | Website certificate. Without one it serves plain HTTP |
| `SQUARE_ACCESS_TOKEN`, `SQUARE_LOCATION_ID` | Website donations |
| `REDDIT_CLIENT_ID`, `REDDIT_CLIENT_SECRET` | Website Reddit posts |
| `DISCORD_BOT_TOKEN` | Website Discord messages (switched off in the code) |

The website keeps a connection that listens for live updates, so it needs a direct or session connection, not a
transaction pooler. If that connection drops, the website stops; `web/startup.sh` restarts it.

Read the known payment webhook bug in [KNOWN_BUGS.md](KNOWN_BUGS.md) before setting the Square variables anywhere real.
