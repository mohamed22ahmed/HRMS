-- A normal week with a name, for example "Office hours".
CREATE TABLE work_schedules (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    name VARCHAR(150) NOT NULL,
    description TEXT,
    timezone VARCHAR(100) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_by UUID,
    updated_by UUID,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_work_schedules_status CHECK (status IN ('ACTIVE', 'INACTIVE')),
    CONSTRAINT uk_work_schedules_name UNIQUE (tenant_id, name),
    -- Other tables point to both columns, so nobody can use a schedule of another company.
    CONSTRAINT uk_work_schedules_tenant_id_id UNIQUE (tenant_id, id)
);
