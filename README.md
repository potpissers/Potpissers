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
| `docs/` | [Website design](docs/website-design.md) and old design notes |

Bugs that are known and not fixed are in [KNOWN_BUGS.md](KNOWN_BUGS.md).

## Java packages

Under `com.memeasaur.potpissersdefault`, each package only uses the ones below it:

| Layer | Packages |
|---|---|
| Plugin entry and startup | the root package |
| What happens on events and commands | `Listeners`, `Commands` |
| Where modes differ | `hooks`, `hooks.variant`, then the mode's own `Listeners.*` and `Commands.*` |
| Players, parties, factions, fights and timers | `player` |
| Loot, world state and helpers | `loot`, `world`, `Util.*` |
| Server handles, settings and constants | `server`, `mode`, `chat`, `Classes`, `Util.Constants.*` |

`Classes` holds `ClaimCoordinate` and `LocationCoordinate` only. Saved claim and warp files contain those names, so
they must not be renamed or moved.

Code that player data calls, and that differs by mode, goes in `player.PlayerModeHooks`; other differences go in
`hooks.ModeHooks`.

`./gradlew build` and `./gradlew assemble` fail if packages depend on each other in a circle (the test is in
`architecture-test/`). It reads compiled classes, so it cannot see a use of a `static final` number or string, which
Java copies into the caller.

## Build

Java 21 (`JAVA_HOME`), then:

    ./gradlew assemble

The jars are in `plugins/<mode>/build/libs/` and `proxy/build/libs/`.

The website needs Go 1.24 or newer:

    cd web
    go build .

## Run the website

Needs Docker (running), the [Supabase CLI](https://supabase.com/docs/guides/local-development/cli/getting-started)
and Go 1.24 or newer. On Windows, from the repository root:

    .\start.cmd

It starts the database if needed, builds and runs the website, and prints its address
(<http://127.0.0.1:8080> by default). It reads `.env.local`, or `.env.local.example` if there is none.
A new database is empty: no servers and no players. It never wipes or resets the database.

To show the data of a backup, give its path. This needs Python 3, asks first, and **wipes the local database**:

    .\start.cmd path\to\backup.sql

Elsewhere, run `supabase start`, load the variables, then `cd web && go build . && ./Potpissers-web`.

Without Square or Reddit credentials the website runs with donations and Reddit posts off. Reading Discord messages
is switched off in the code. New players' names are looked up at Mojang by UUID; if Mojang has no name or can't be
reached, the UUID is shown.

## Minecraft servers

Needs Java 21 and Bash, and the database running with `.env.local` copied from `.env.local.example`. First put the
three server jars in place as [servers/README.md](servers/README.md) describes. The scripts download the other jars,
and `start.sh` accepts the [Minecraft EULA](https://aka.ms/MinecraftEULA) for you.

    ./servers/velocity/startup.sh     # the proxy
    ./servers/start.sh hub            # and each mode you want, each in its own terminal

Connect to `127.0.0.1` with Minecraft. The proxy checks your Mojang account, and each server's whitelist is on.

## Going online

Not tried yet. The design is in [docs/website-design.md](docs/website-design.md).

The website needs one always-on host and:

- the program, which holds the whole frontend and runs from any folder
- a hosted Supabase project with the migrations applied: see [supabase/README.md](supabase/README.md#production)
- the variables below, as listed in `.env.production.example`
- optionally a certificate, and the MineZ map folder

Build the Linux program from Windows (PowerShell), then copy `web/Potpissers-web-linux` to the host:

    $env:GOOS = "linux"; $env:GOARCH = "amd64"; $env:CGO_ENABLED = "0"
    go build -C web -o Potpissers-web-linux .
    Remove-Item Env:GOOS, Env:GOARCH, Env:CGO_ENABLED

For `POSTGRES_CONNECTION_STRING` use the direct connection or the session pooler (port 5432), **never the
transaction pooler** (port 6543): the website listens for live updates. If that connection drops, the website stops,
so run it under something that restarts it, such as `web/startup.sh` or a systemd service.

On the game server host, `ENV_FILE=.env.production` makes the server scripts use that file (give its full path).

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
| `MZ_MAP_DIR` | Website MineZ map folder, `frontend/mz-map` under the working folder if unset |
| `SQUARE_ACCESS_TOKEN`, `SQUARE_LOCATION_ID` | Website donations |
| `REDDIT_CLIENT_ID`, `REDDIT_CLIENT_SECRET` | Website Reddit posts |
| `DISCORD_BOT_TOKEN` | Website Discord messages (switched off in the code) |

Read the known payment webhook bug in [KNOWN_BUGS.md](KNOWN_BUGS.md) before setting the Square variables anywhere real.
