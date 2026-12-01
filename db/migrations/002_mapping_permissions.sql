INSERT INTO permissions (name, description) VALUES
    ('STUDENT_ACCOUNT_LINK', 'Review candidates and link a verified student account'),
    ('STUDENT_ACCOUNT_UNLINK', 'Remove a student account link')
ON CONFLICT DO NOTHING;

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r CROSS JOIN permissions p
WHERE r.name = 'ADMIN' AND p.name IN ('STUDENT_ACCOUNT_LINK', 'STUDENT_ACCOUNT_UNLINK')
ON CONFLICT DO NOTHING;

UPDATE permissions SET description = 'Update an application account email' WHERE name = 'USER_UPDATE';
