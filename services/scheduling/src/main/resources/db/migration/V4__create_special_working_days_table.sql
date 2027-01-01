-- A free day on which the whole company works, for example a Saturday for the stock count.
CREATE TABLE special_working_days (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    date DATE NOT NULL,
    name VARCHAR(150) NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    description TEXT,
    created_by UUID,
    updated_by UUID,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_special_working_days_hours CHECK (end_time > start_time),
    CONSTRAINT uk_special_working_days_date UNIQUE (tenant_id, date)
);
