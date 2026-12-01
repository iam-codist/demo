INSERT INTO roles (name, description) VALUES
    ('ADMIN', 'Manages student records, accounts and access'),
    ('TEACHER', 'Reads, creates and updates individual academic records'),
    ('STUDENT', 'Manages their own account profile');

INSERT INTO permissions (name, description) VALUES
    ('STUDENT_READ', 'Read academic records'),
    ('STUDENT_CREATE', 'Create one academic record'),
    ('STUDENT_UPDATE', 'Update one academic record'),
    ('STUDENT_DELETE', 'Delete one academic record'),
    ('STUDENT_BULK_CREATE', 'Create a batch of academic records'),
    ('STUDENT_BULK_DELETE', 'Delete a batch of academic records'),
    ('PROFILE_READ', 'Read own account and linked academic record'),
    ('PROFILE_UPDATE', 'Update own contact email'),
    ('USER_READ', 'Read application accounts'),
    ('USER_CREATE', 'Create application accounts'),
    ('USER_UPDATE', 'Update contact email or link academic records'),
    ('USER_DISABLE', 'Enable or disable accounts'),
    ('ROLE_READ', 'Read roles and their permissions'),
    ('ROLE_ASSIGN', 'Assign account roles'),
    ('ROLE_MANAGE', 'Create roles and maintain their permissions'),
    ('PERMISSION_READ', 'Read the permissions catalog'),
    ('PERMISSION_MANAGE', 'Maintain the permissions catalog');

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r CROSS JOIN permissions p
WHERE r.name = 'ADMIN'
   OR (r.name IN ('TEACHER', 'STUDENT') AND p.name IN ('PROFILE_READ', 'PROFILE_UPDATE'))
   OR (r.name = 'TEACHER' AND p.name IN ('STUDENT_READ', 'STUDENT_CREATE', 'STUDENT_UPDATE'));
