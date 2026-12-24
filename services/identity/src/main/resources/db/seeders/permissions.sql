INSERT INTO permissions (id, name, code, description, module, action, is_active)
VALUES
    ('20000000-0000-4000-8000-000000000001', 'View users', 'users.read', 'View user records.', 'users', 'read', TRUE),
    ('20000000-0000-4000-8000-000000000002', 'Create users', 'users.create', 'Create user records.', 'users', 'create', TRUE),
    ('20000000-0000-4000-8000-000000000003', 'Update users', 'users.update', 'Update user records.', 'users', 'update', TRUE),
    ('20000000-0000-4000-8000-000000000004', 'Delete users', 'users.delete', 'Delete user records.', 'users', 'delete', TRUE),
    ('20000000-0000-4000-8000-000000000005', 'View roles', 'roles.read', 'View role records.', 'roles', 'read', TRUE),
    ('20000000-0000-4000-8000-000000000006', 'Create roles', 'roles.create', 'Create role records.', 'roles', 'create', TRUE),
    ('20000000-0000-4000-8000-000000000007', 'Update roles', 'roles.update', 'Update role records.', 'roles', 'update', TRUE),
    ('20000000-0000-4000-8000-000000000008', 'Delete roles', 'roles.delete', 'Delete role records.', 'roles', 'delete', TRUE),
    ('20000000-0000-4000-8000-000000000009', 'View permissions', 'permissions.read', 'View permission records.', 'permissions', 'read', TRUE),
    ('20000000-0000-4000-8000-000000000010', 'Create permissions', 'permissions.create', 'Create permission records.', 'permissions', 'create', TRUE),
    ('20000000-0000-4000-8000-000000000011', 'Update permissions', 'permissions.update', 'Update permission records.', 'permissions', 'update', TRUE),
    ('20000000-0000-4000-8000-000000000012', 'Delete permissions', 'permissions.delete', 'Delete permission records.', 'permissions', 'delete', TRUE),
    ('20000000-0000-4000-8000-000000000013', 'View tenants', 'tenants.read', 'View tenant records.', 'tenants', 'read', TRUE),
    ('20000000-0000-4000-8000-000000000014', 'Create tenants', 'tenants.create', 'Create tenant records.', 'tenants', 'create', TRUE),
    ('20000000-0000-4000-8000-000000000015', 'Update tenants', 'tenants.update', 'Update tenant records.', 'tenants', 'update', TRUE),
    ('20000000-0000-4000-8000-000000000016', 'Delete tenants', 'tenants.delete', 'Delete tenant records.', 'tenants', 'delete', TRUE)
ON CONFLICT (code) DO NOTHING;
