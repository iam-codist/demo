-- For a database from the original lesson (users.role exists).
-- Run with psql -X -f src/test/postgresql/rehearse-legacy-ownership.sql.
\set ON_ERROR_STOP on
BEGIN ISOLATION LEVEL REPEATABLE READ;
CREATE TEMP TABLE students (LIKE public.students INCLUDING ALL);
CREATE TEMP TABLE users (LIKE public.users INCLUDING ALL);
SET LOCAL search_path TO pg_temp;
INSERT INTO pg_temp.students (id,name,department,roll_number)
SELECT id,name,department,roll_number FROM public.students;
INSERT INTO pg_temp.users (id,username,email,password,role,enabled) OVERRIDING SYSTEM VALUE
SELECT id,username,email,password,role,enabled FROM public.users;

\ir ../../../db/migrations/001_student_accounts.sql
\ir ../../../db/migrations/002_mapping_permissions.sql

DO $verify$
DECLARE
    academic integer;
    account bigint;
BEGIN
    IF (SELECT count(*) FROM pg_temp.students) <> (SELECT count(*) FROM public.students)
       OR EXISTS (SELECT id,name,department,roll_number FROM public.students EXCEPT ALL
                  SELECT id,name,department,roll_number FROM pg_temp.students)
       OR EXISTS (SELECT FROM pg_temp.students WHERE user_id IS NOT NULL) THEN
        RAISE EXCEPTION 'Academic records changed during migration';
    END IF;
    IF (SELECT count(*) FROM pg_temp.users) <> (SELECT count(*) FROM public.users)
       OR EXISTS (SELECT id,username,email,password,enabled,role FROM public.users EXCEPT ALL
                  SELECT u.id,u.username,u.email,u.password,u.enabled,r.name
                  FROM pg_temp.users u JOIN pg_temp.user_roles ur ON ur.user_id=u.id
                  JOIN pg_temp.roles r ON r.id=ur.role_id) THEN
        RAISE EXCEPTION 'Account identity, credentials or roles changed';
    END IF;
    IF (SELECT count(*) FROM pg_temp.role_permissions rp JOIN pg_temp.permissions p ON p.id=rp.permission_id
        JOIN pg_temp.roles r ON r.id=rp.role_id WHERE r.name='ADMIN'
        AND p.name IN ('STUDENT_ACCOUNT_LINK','STUDENT_ACCOUNT_UNLINK')) <> 2 THEN
        RAISE EXCEPTION 'Expected both mapping grants on ADMIN';
    END IF;
    SELECT s.id, u.id INTO academic, account FROM pg_temp.students s CROSS JOIN pg_temp.users u
        JOIN pg_temp.user_roles ur ON ur.user_id=u.id JOIN pg_temp.roles r ON r.id=ur.role_id
        WHERE r.name='STUDENT' AND u.enabled AND s.id <> u.id ORDER BY s.id, u.id LIMIT 1;
    IF FOUND THEN
        UPDATE pg_temp.students SET user_id=account WHERE id=academic;
        IF (SELECT s.id FROM pg_temp.students s JOIN pg_temp.users u ON u.id=s.user_id
            WHERE u.id=account) IS DISTINCT FROM academic THEN
            RAISE EXCEPTION 'Ownership lookup returned the wrong student';
        END IF;
        UPDATE pg_temp.students SET user_id=NULL WHERE id=academic;
    END IF;
END
$verify$;
ROLLBACK;
SELECT current_database() AS database_name, count(*) AS academic_records,
       (SELECT count(*) FROM public.users) AS accounts,
       md5(coalesce(string_agg(to_jsonb(s)::text,'|' ORDER BY s.id),'')) AS academic_fingerprint,
       'Upgrade rehearsal passed' AS result
FROM public.students s;
