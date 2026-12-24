INSERT INTO roles (id, tenant_id, name, code, description, is_active)
VALUES
    ('10000000-0000-4000-8000-000000000001', NULL, 'Administrator', 'ADMIN', 'Full access to identity and HRMS features.', TRUE),
    ('10000000-0000-4000-8000-000000000002', NULL, 'HR Manager', 'HR_MANAGER', 'Manage employees and HR operations.', TRUE),
    ('10000000-0000-4000-8000-000000000003', NULL, 'Manager', 'MANAGER', 'Review and manage team records.', TRUE),
    ('10000000-0000-4000-8000-000000000004', NULL, 'Employee', 'EMPLOYEE', 'Standard employee access.', TRUE)
ON CONFLICT (id) DO NOTHING;
