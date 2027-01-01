-- A round of shifts that comes again and again, for example two mornings, two evenings, one night and one day off.
CREATE TABLE shift_rotations (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    name VARCHAR(150) NOT NULL,
    description TEXT,
    rotation_type VARCHAR(20) NOT NULL,
    cycle_length INTEGER NOT NULL, -- how many days one round takes
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_by UUID,
    updated_by UUID,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_shift_rotations_type CHECK (rotation_type IN ('DAILY', 'WEEKLY', 'CUSTOM')),
    CONSTRAINT chk_shift_rotations_cycle_length CHECK (cycle_length > 0),
    CONSTRAINT chk_shift_rotations_status CHECK (status IN ('ACTIVE', 'INACTIVE')),
    CONSTRAINT uk_shift_rotations_name UNIQUE (tenant_id, name),
    -- Other tables point to both columns, so nobody can use a rotation of another company.
    CONSTRAINT uk_shift_rotations_tenant_id_id UNIQUE (tenant_id, id)
);
