#!/usr/bin/env bash
# Starts a game server: ./start.sh <mode>, and restarts it when it stops.
# The server runs in run/<mode>/. Every start replaces its configs and plugin jars with the shared ones;
# worlds, player data and anything else in there are left alone.
# PREPARE_ONLY=true builds the run folder and exits.
set -euo pipefail

SERVERS="$(cd "$(dirname "$0")" && pwd)"
. "$SERVERS/common.sh"

MODE="${1:-}"
[ -f "$SERVERS/modes/$MODE.env" ] || fail "usage: ./start.sh <$(cd "$SERVERS/modes" && ls *.env | sed 's/\.env$//' | paste -sd'|')>"
. "$SERVERS/modes/$MODE.env"

RUN="$SERVERS/run/$MODE"
JARS="$SERVERS/jars"
PLUGIN="$ROOT/plugins/$MODE/build/libs/Potpissers-default-1.0-SNAPSHOT.jar"

# Whether jars/plugins holds a jar whose name starts with $1, in any letter case.
has_jar() (
    shopt -s nocaseglob nullglob
    found=("$JARS/plugins/$1"*.jar)
    [ ${#found[@]} -gt 0 ]
)

check_jars() {
    [ -f "$PLUGIN" ] || fail "$PLUGIN is missing. Run ./gradlew assemble."
    [ -f "$JARS/$SERVER_JAR" ] || fail "$JARS/$SERVER_JAR is missing. See servers/README.md."
    if [ "$VIAVERSION" = true ]; then
        has_jar ViaVersion || fail "ViaVersion's jar is missing from $JARS/plugins. See servers/README.md."
    fi
    [ "${ALLOW_MISSING_PLUGINS:-}" != true ] || return 0
    local name
    for name in GrimAC LightAntiCheat FastAsyncWorldEdit; do
        has_jar "$name" ||
            fail "$name's jar is missing from $JARS/plugins. See servers/README.md, or set ALLOW_MISSING_PLUGINS=true."
    done
}

prepare() {
    check_jars
    mkdir -p "$RUN/plugins"

    # Shared configs. server.properties is the only one with per-mode settings.
    local item
    for item in "$SERVERS/shared/"*; do
        case "${item##*/}" in
            server.properties | ViaVersions) ;;
            *) cp -r "$item" "$RUN/" ;;
        esac
    done
    sed -e "s/^server-port=.*/server-port=$PORT/" -e "s/^query\.port=.*/query.port=$PORT/" \
        "$SERVERS/shared/server.properties" > "$RUN/server.properties"
    sed -i "s/REPLACE_WITH_FORWARDING_SECRET/$(forwarding_secret)/" "$RUN/config/paper-global.yml"

    rm -f "$RUN/plugins/"*.jar
    cp "$PLUGIN" "$RUN/plugins/"
    local jar
    for jar in "$JARS/plugins/"*.jar; do
        [ -f "$jar" ] || continue
        # HCF and MineZ must not have ViaVersion or its add-ons.
        if [ "$VIAVERSION" != true ] && [[ "${jar##*/}" == Via* ]]; then
            continue
        fi
        cp "$jar" "$RUN/plugins/"
    done
    if [ "$VIAVERSION" = true ]; then
        mkdir -p "$RUN/plugins/ViaVersion"
        cp "$SERVERS/shared/ViaVersions/config.yml" "$RUN/plugins/ViaVersion/"
    fi
}

load_environment
prepare
if [ "${PREPARE_ONLY:-}" = true ]; then
    echo "Prepared $RUN"
    exit 0
fi
require_variables JAVA_POSTGRES_CONNECTION_STRING JAVA_AES_IP_REFERRAL_REFERRER_KEY JAVA_AES_IP_REFERRAL_IP_KEY \
    JAVA_AES_CURRENT_PUNISHMENTS_IP_KEY JAVA_AES_CURRENT_DEATHBANS_IP_KEY JAVA_AES_CURRENT_BANDITS_IP_KEY
grep -qs '^eula=true' "$RUN/eula.txt" ||
    fail "Read https://aka.ms/MinecraftEULA and, if you accept it, put eula=true in $RUN/eula.txt"

cd "$RUN"
while true; do
    "$JAVA" -Xms$MEMORY -Xmx$MEMORY --add-modules=jdk.incubator.vector -XX:+UseG1GC -XX:+ParallelRefProcEnabled -XX:MaxGCPauseMillis=200 -XX:+UnlockExperimentalVMOptions -XX:+DisableExplicitGC -XX:+AlwaysPreTouch -XX:G1HeapWastePercent=5 -XX:G1MixedGCCountTarget=4 -XX:InitiatingHeapOccupancyPercent=15 -XX:G1MixedGCLiveThresholdPercent=90 -XX:G1RSetUpdatingPauseTimePercent=5 -XX:SurvivorRatio=32 -XX:+PerfDisableSharedMem -XX:MaxTenuringThreshold=1 -Dusing.aikars.flags=https://mcflags.emc.gs -Daikars.new.flags=true -XX:G1NewSizePercent=30 -XX:G1MaxNewSizePercent=40 -XX:G1HeapRegionSize=8M -XX:G1ReservePercent=20 -jar "$JARS/$SERVER_JAR" --nogui || true

    echo Server restarting...
    echo Press CTRL + C to stop.
    sleep 1
    prepare
done
