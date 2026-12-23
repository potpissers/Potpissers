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

## Jars

Supply the three server jars yourself. They are builds of [Purpur](https://purpurmc.org) 1.21.4 with no download, and
are not in this repository. Plain Purpur 1.21.4 should run the plugins, without whatever those builds changed.

| File | Used by |
|---|---|
| `jars/vanilla.jar` | hub |
| `jars/combatrevert.jar` | cubecore, HCF |
| `jars/combatrevertminez.jar` | kollusion, MineZ |

The start scripts download the rest when it is missing, at the versions and SHA-256 checksums in
[downloads.txt](downloads.txt): Velocity 3.4, GrimAC, LightAntiCheat, FastAsyncWorldEdit and, for hub, cubecore and
kollusion only, ViaVersion, ViaBackwards and ViaRewind. A jar already in `jars/` (whatever its version) is kept. A
download that fails its checksum stops the start.

To use the LabyMod plugin, copy `plugins/labymod/build/libs/CubecoreLaby-1.0-SNAPSHOT.jar` into `jars/plugins/`.

Every start replaces `run/<mode>/`'s configs and the jars in its `plugins/` folder, so change `shared/` and `jars/`,
not the run folder. A config that is not in `shared/` is left alone, as are worlds and player data.

## First start

**`start.sh` accepts the [Minecraft EULA](https://aka.ms/MinecraftEULA) for you**: it writes `eula=true` to
`run/<mode>/eula.txt` and prints a line saying so. The server jars also download Mojang's server file on first start.

The whitelist is on: add yourself with `whitelist add <name>` in the server console.

Settings come from `.env.local` in the repository root, or the file named by `ENV_FILE`.

The proxy and the game servers share `velocity/forwarding.secret`, which is made on first use.
`start.sh` writes it into each server's `config/paper-global.yml`.

## Only the proxy may be reachable

The game servers run with `online-mode=false` and trust the proxy to say who a player is. Anyone who can connect to
ports 30066 to 30070 directly can pose as any player. Firewall those ports so that only the proxy reaches them, and
open only the proxy's port (25565).
