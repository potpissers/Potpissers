#!/usr/bin/env bash
# Regenerates the typed SQL code. Run it after changing a migration or servers/shared/semicolon-separated-sqlite.sql,
# and commit the result. Needs Docker, Java 21 (JAVA_HOME) and Go on PATH; it uses its own temporary database, not the local one.
set -euo pipefail
cd "$(dirname "$0")/.."

if [ -f web/generate-sql.sh ] && ! command -v go >/dev/null; then
    echo "Go is not on PATH: web/generate-sql.sh needs it to regenerate the website's code" >&2
    exit 1
fi

image=public.ecr.aws/supabase/postgres:17.12.0.012
container=potpissers-codegen-$$-$RANDOM

cleanup() {
    docker rm -f -v "$container" >/dev/null 2>&1 || true
    rm -f database/build/codegen.sqlite
}
trap cleanup EXIT
trap 'exit 130' INT TERM

docker run -d --name "$container" -e POSTGRES_PASSWORD=postgres -p 127.0.0.1::5432 "$image" >/dev/null

# The image's first-start setup listens on no network port, so this waits until the setup is over.
for attempt in $(seq 60); do
    docker exec "$container" pg_isready -q -h 127.0.0.1 && break
    [ "$attempt" = 60 ] && { docker logs "$container"; echo "The database did not start" >&2; exit 1; }
    sleep 1
done

for migration in supabase/migrations/*.sql; do
    docker exec -i -e PGPASSWORD=postgres "$container" psql -q -h 127.0.0.1 -U postgres -v ON_ERROR_STOP=1 < "$migration"
done

port=$(docker port "$container" 5432/tcp | head -n 1 | sed 's/.*://')

rm -rf database/src/main/java
mkdir -p database/build
rm -f database/build/codegen.sqlite
./gradlew --no-configuration-cache -q :database:jooqCodegenPostgres :database:jooqCodegenSqlite \
    "-PpostgresUrl=jdbc:postgresql://127.0.0.1:$port/postgres"

if [ -f web/generate-sql.sh ]; then
    bash web/generate-sql.sh "postgresql://postgres:postgres@127.0.0.1:$port/postgres"
fi
