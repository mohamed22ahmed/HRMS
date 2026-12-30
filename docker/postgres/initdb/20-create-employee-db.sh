#!/usr/bin/env bash
set -euo pipefail

if [[ -z "${EMPLOYEE_DB:-}" ]]; then
  echo "EMPLOYEE_DB must be set to create the employee database" >&2
  exit 1
fi

psql \
  --set=ON_ERROR_STOP=1 \
  --username "$POSTGRES_USER" \
  --dbname "$POSTGRES_DB" \
  --set=employee_db="$EMPLOYEE_DB" <<'SQL'
SELECT format('CREATE DATABASE %I', :'employee_db')
WHERE NOT EXISTS (
  SELECT 1 FROM pg_database WHERE datname = :'employee_db'
) \gexec
SQL
