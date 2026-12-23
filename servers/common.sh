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

# Whether jars/plugins holds a jar whose name starts with $1, in any letter case.
has_jar() (
    shopt -s nocaseglob nullglob
    found=("$SERVERS/jars/plugins/$1"*.jar)
    [ ${#found[@]} -gt 0 ]
)

# Downloads the file of downloads.txt whose name starts with $1, unless a matching jar is already there.
download() {
    local file sha url part
    read -r file sha url < <(awk -v name="$1" '!/^#/ && (index($1, name) == 1 || index($1, "plugins/" name "-") == 1)' \
        "$SERVERS/downloads.txt")
    local target="$SERVERS/jars/$file"
    case "$file" in
        plugins/*) has_jar "$1" && return 0 ;;
        *) [ -f "$target" ] && return 0 ;;
    esac
    mkdir -p "$(dirname "$target")"
    part="$(mktemp "$target.XXXXXX")" # its own file, as several servers may start at once
    echo "Downloading $url"
    if ! curl -fsSL --retry 2 -A potpissers-setup -o "$part" "$url"; then
        rm -f "$part"
        fail "$target is missing and could not be downloaded. Put it there by hand."
    fi
    if [ "$(sha256sum "$part" | cut -d' ' -f1)" != "$sha" ]; then
        rm -f "$part"
        fail "The download of $file does not match its SHA-256 in downloads.txt. Not starting."
    fi
    mv "$part" "$target"
}

# The secret the proxy and the game servers share. Made up on first use and never committed.
forwarding_secret() {
    local file="$SERVERS/velocity/forwarding.secret"
    [ -s "$file" ] || head -c 24 /dev/urandom | od -An -tx1 | tr -d ' \n' > "$file"
    cat "$file"
}
