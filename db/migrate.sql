\set ON_ERROR_STOP on
BEGIN;
-- Serialize concurrent invocations, including the first one on an empty database.
SELECT pg_advisory_xact_lock(731045902);
CREATE TABLE IF NOT EXISTS demo_schema_migrations (
    version integer PRIMARY KEY,
    applied_at timestamptz NOT NULL DEFAULT CURRENT_TIMESTAMP
);
SELECT NOT EXISTS (SELECT FROM demo_schema_migrations WHERE version = 1) AS apply_v1 \gset
\if :apply_v1
    \ir migrations/001_student_accounts.sql
    INSERT INTO demo_schema_migrations (version) VALUES (1);
\endif
SELECT NOT EXISTS (SELECT FROM demo_schema_migrations WHERE version = 2) AS apply_v2 \gset
\if :apply_v2
    \ir migrations/002_mapping_permissions.sql
    INSERT INTO demo_schema_migrations (version) VALUES (2);
\endif
SELECT NOT EXISTS (SELECT FROM demo_schema_migrations WHERE version = 3) AS apply_v3 \gset
\if :apply_v3
    \ir migrations/003_student_link_requests.sql
    INSERT INTO demo_schema_migrations (version) VALUES (3);
\endif
COMMIT;
