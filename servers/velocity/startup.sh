#!/usr/bin/env bash
# Starts the Velocity proxy in this folder, and restarts it when it stops.
set -euo pipefail

HERE="$(cd "$(dirname "$0")" && pwd)"
SERVERS="$(dirname "$HERE")"
. "$SERVERS/common.sh"

VELOCITY_JAR="$SERVERS/jars/velocity.jar"
PLUGIN="$ROOT/proxy/build/libs/potpissers-velocity-1.0-SNAPSHOT.jar"

load_environment
[ -f "$PLUGIN" ] || fail "$PLUGIN is missing. Run ./gradlew assemble."
[ -f "$VELOCITY_JAR" ] || fail "$VELOCITY_JAR is missing. See servers/README.md."
require_variables POSTGRES_JDBC_URL JAVA_AES_IP_REFERRAL_IP_KEY
forwarding_secret > /dev/null

cd "$HERE"
while true; do
    cp "$PLUGIN" plugins/
    "$JAVA" -Xms1536M -Xmx1536M -XX:+AlwaysPreTouch -XX:+ParallelRefProcEnabled -XX:+UnlockExperimentalVMOptions -XX:+UseG1GC -XX:G1HeapRegionSize=4M -XX:MaxInlineLevel=15 -jar "$VELOCITY_JAR" || true
    echo Server restarting...
    echo Press CTRL + C to stop.
    sleep 1
done
