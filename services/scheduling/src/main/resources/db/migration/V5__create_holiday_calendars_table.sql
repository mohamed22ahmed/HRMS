-- A list of holidays with a name, for example "Egypt".
CREATE TABLE holiday_calendars (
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

    CONSTRAINT chk_holiday_calendars_status CHECK (status IN ('ACTIVE', 'INACTIVE')),
    CONSTRAINT uk_holiday_calendars_name UNIQUE (tenant_id, name),
    -- Other tables point to both columns, so nobody can use a calendar of another company.
    CONSTRAINT uk_holiday_calendars_tenant_id_id UNIQUE (tenant_id, id)
);
