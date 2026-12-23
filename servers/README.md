# Servers

    ./start.sh <hub|cubecore|kollusion|hcf|minez>    # a game server
    ./velocity/startup.sh                            # the proxy

Both are Bash scripts (on Windows, run them from Git Bash). Build first with `./gradlew assemble`.
`JAVA_HOME` picks the Java 21 to use.

| | |
|---|---|
| `shared/` | Configs every game server gets |
| `modes/*.env` | Each mode's port, memory, server jar and whether it has ViaVersion |
| `velocity/` | The proxy's config and script. It runs in that folder |
| `run/<mode>/` | Created by `start.sh`, not committed: worlds, player data, logs |
| `jars/` | Jars you supply, not committed |

## Jars to supply

| File | What it is |
|---|---|
| `jars/vanilla.jar` | Minecraft 1.21.4 server (Purpur or another Paper fork), for hub |
| `jars/combatrevert.jar` | The same, for cubecore and HCF |
| `jars/combatrevertminez.jar` | The same, for kollusion and MineZ |
| `jars/velocity.jar` | Velocity 3.4 |
| `jars/plugins/ViaVersion*.jar` | ViaVersion, used by hub, cubecore and kollusion only |
| `jars/plugins/` GrimAC, LightAntiCheat, FastAsyncWorldEdit | Their configs are in `shared/`. To start without them, set `ALLOW_MISSING_PLUGINS=true` |

The original server jars are not in this repository; they are builds of [Purpur](https://purpurmc.org) 1.21.4.
Plain Purpur 1.21.4 should run the plugins, without whatever those builds changed.

ViaRewind and ViaBackwards also go in `jars/plugins/`, and reach the same three modes as ViaVersion. To use the
LabyMod plugin, copy `plugins/labymod/build/libs/CubecoreLaby-1.0-SNAPSHOT.jar` there too.

Every start replaces `run/<mode>/`'s configs and the jars in its `plugins/` folder, so change `shared/` and `jars/`,
not the run folder. A config that is not in `shared/` is left alone, as are worlds and player data.

## First start

`start.sh` stops and asks you to accept the
[Minecraft EULA](https://aka.ms/MinecraftEULA) by writing `eula=true` to `run/<mode>/eula.txt`.
The whitelist is on: add yourself with `whitelist add <name>` in the server console.

Settings come from `.env.local` in the repository root, or the file named by `ENV_FILE`.

The proxy and the game servers share `velocity/forwarding.secret`, which is made on first use.
`start.sh` writes it into each server's `config/paper-global.yml`.

## Only the proxy may be reachable

The game servers run with `online-mode=false` and trust the proxy to say who a player is. Anyone who can connect to
ports 30066 to 30070 directly can pose as any player. Firewall those ports so that only the proxy reaches them, and
open only the proxy's port (25565).
