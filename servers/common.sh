# Shared by start.sh and velocity/startup.sh. SERVERS is the servers folder.
ROOT="$(cd "$SERVERS/.." && pwd)"
JAVA="${JAVA_HOME:+$JAVA_HOME/bin/}java"

fail() {
    echo "ERROR: $*" >&2
    exit 1
}

# Variables from .env.local, or from the file named by ENV_FILE. Without one, the current environment is used.
load_environment() {
    local file="${ENV_FILE:-$ROOT/.env.local}"
    if [ -f "$file" ]; then
        set -a
        . "$file"
        set +a
    elif [ -n "${ENV_FILE:-}" ]; then
        fail "ENV_FILE does not exist: $ENV_FILE"
    fi
}

require_variables() {
    local name
    for name in "$@"; do
        [ -n "${!name:-}" ] || fail "$name is not set. Copy .env.local.example to .env.local."
    done
}

# The secret the proxy and the game servers share. Made up on first use and never committed.
forwarding_secret() {
    local file="$SERVERS/velocity/forwarding.secret"
    [ -s "$file" ] || head -c 24 /dev/urandom | od -An -tx1 | tr -d ' \n' > "$file"
    cat "$file"
}
