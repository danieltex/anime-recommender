#!/usr/bin/env bash
# Creates the role and database from .env.example on a local PostgreSQL (no Docker needed).
# Usage: scripts/setup-db.sh   (override with DB_USER / DB_PASSWORD / DB_NAME / PGHOST / PGPORT)
set -euo pipefail

DB_USER="${DB_USER:-app_user}"
DB_PASSWORD="${DB_PASSWORD:-app_password}"
DB_NAME="${DB_NAME:-anime_recommender}"

# Run as the postgres superuser: via sudo when available, otherwise as the current user.
if command -v sudo >/dev/null && id postgres >/dev/null 2>&1 && [ "$(id -un)" != postgres ]; then
  psql_admin() { sudo -u postgres psql -v ON_ERROR_STOP=1 "$@"; }
else
  psql_admin() { psql -v ON_ERROR_STOP=1 -d postgres "$@"; }
fi

psql_admin -tAc "SELECT 1 FROM pg_roles WHERE rolname='${DB_USER}'" | grep -q 1 ||
  psql_admin -c "CREATE ROLE ${DB_USER} LOGIN PASSWORD '${DB_PASSWORD}'"
psql_admin -tAc "SELECT 1 FROM pg_database WHERE datname='${DB_NAME}'" | grep -q 1 ||
  psql_admin -c "CREATE DATABASE ${DB_NAME} OWNER ${DB_USER}"

echo "Database '${DB_NAME}' ready for user '${DB_USER}'."
