#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../../.."

export PGHOST="${PGHOST:-localhost}" PGPORT="${PGPORT:-5432}"
export PGDATABASE="${PGDATABASE:-student_management}" PGUSER="${PGUSER:-student_app}"
if [[ -z "${PGPASSWORD:-}" ]]; then
    read -rsp "PostgreSQL password for $PGUSER: " PGPASSWORD
    echo
fi
export PGPASSWORD
# Use identical scalar connection parameters for psql and the JDBC datasource.
[[ "$PGHOST" =~ ^[A-Za-z0-9.-]+$ && "$PGPORT" =~ ^[0-9]+$ && "$PGDATABASE" =~ ^[A-Za-z0-9_]+$ ]] || {
    echo 'Use a TCP hostname, numeric port and an alphanumeric database name.' >&2
    exit 1
}
export PGCONNECT_TIMEOUT=5
psql_cmd=(psql -X -w -v ON_ERROR_STOP=1)
schema=$("${psql_cmd[@]}" -Atqc "select 'demo_ownership_test_' || replace(gen_random_uuid()::text, '-', '')")
[[ "$schema" =~ ^demo_ownership_test_[a-f0-9]{32}$ ]]
"${psql_cmd[@]}" -qc "create schema $schema"
cleanup() {
    "${psql_cmd[@]}" -qc "drop schema $schema cascade"
}
trap cleanup EXIT
export DEMO_OWNERSHIP_TEST_SCHEMA="$schema"
PGOPTIONS="-c search_path=$schema" "${psql_cmd[@]}" -f db/migrate.sql
./mvnw "$@" -Dtest=DemoApplicationTests test
