-- One kind of shift, for example "Night", from 22:00 to 06:00.
CREATE TABLE shifts (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    name VARCHAR(150) NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    timezone VARCHAR(100) NOT NULL,
    crosses_midnight BOOLEAN NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_by UUID,
    updated_by UUID,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- A shift ends on the next day when its end isn't later than its start.
    CONSTRAINT chk_shifts_crosses_midnight CHECK (crosses_midnight = (end_time <= start_time)),
    CONSTRAINT chk_shifts_status CHECK (status IN ('ACTIVE', 'INACTIVE')),
    CONSTRAINT uk_shifts_name UNIQUE (tenant_id, name),
    -- Other tables point to both columns, so nobody can use a shift of another company.
    CONSTRAINT uk_shifts_tenant_id_id UNIQUE (tenant_id, id)
);
