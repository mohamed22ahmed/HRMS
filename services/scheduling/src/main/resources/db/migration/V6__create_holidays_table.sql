-- The holidays in a calendar. A holiday can be longer than one day.
CREATE TABLE holidays (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    calendar_id UUID NOT NULL,
    name VARCHAR(150) NOT NULL,
    type VARCHAR(20) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL, -- the last day. For a holiday of one day, it's the same as start_date
    description TEXT,
    created_by UUID,
    updated_by UUID,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_holidays_calendar FOREIGN KEY (tenant_id, calendar_id) REFERENCES holiday_calendars (tenant_id, id),
    CONSTRAINT chk_holidays_type CHECK (type IN ('PUBLIC', 'COMPANY', 'RELIGIOUS', 'OTHER')),
    CONSTRAINT chk_holidays_dates CHECK (end_date >= start_date),
    CONSTRAINT uk_holidays_name UNIQUE (calendar_id, start_date, name)
);

CREATE INDEX idx_holidays_start_date ON holidays (tenant_id, start_date);
