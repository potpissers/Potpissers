#!/usr/bin/env bash
# Regenerates db/ from queries.sql. Needs Go and a database with the migrations in supabase/migrations applied:
#   web/generate-sql.sh postgresql://user:password@host:port/database
set -euo pipefail
export SQLC_DATABASE_URL="${1:?usage: generate-sql.sh <postgres url>}"
cd "$(dirname "$0")"
go run github.com/sqlc-dev/sqlc/cmd/sqlc@v1.32.0 generate
