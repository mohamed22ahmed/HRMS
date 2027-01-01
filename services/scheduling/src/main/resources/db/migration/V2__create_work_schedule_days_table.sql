-- The weekdays of a schedule. A weekday that isn't here is a free day.
CREATE TABLE work_schedule_days (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    schedule_id UUID NOT NULL,
    day_of_week INTEGER NOT NULL, -- 1 is Monday, 7 is Sunday
    is_working_day BOOLEAN NOT NULL,
    start_time TIME,
    end_time TIME,
    created_by UUID,
    updated_by UUID,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_work_schedule_days_schedule FOREIGN KEY (tenant_id, schedule_id) REFERENCES work_schedules (tenant_id, id),
    CONSTRAINT chk_work_schedule_days_day_of_week CHECK (day_of_week BETWEEN 1 AND 7),
    -- A working day has hours, and a free day has none. If somebody works past midnight, that's a shift.
    CONSTRAINT chk_work_schedule_days_hours CHECK (
        CASE WHEN is_working_day
            THEN start_time IS NOT NULL AND end_time IS NOT NULL AND end_time > start_time
            ELSE start_time IS NULL AND end_time IS NULL
        END
    ),
    -- Every weekday only once. This is checked at the end of the transaction, so you can replace the whole week in one step.
    CONSTRAINT uk_work_schedule_days_day UNIQUE (schedule_id, day_of_week) DEFERRABLE INITIALLY DEFERRED
);
