-- On which weekdays a shift runs, and from when to when.
CREATE TABLE shift_days (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    shift_id UUID NOT NULL,
    day_of_week INTEGER NOT NULL, -- 1 is Monday, 7 is Sunday
    is_working_day BOOLEAN NOT NULL,
    start_time TIME,
    end_time TIME,
    crosses_midnight BOOLEAN NOT NULL DEFAULT FALSE,
    created_by UUID,
    updated_by UUID,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_shift_days_shift FOREIGN KEY (tenant_id, shift_id) REFERENCES shifts (tenant_id, id),
    CONSTRAINT chk_shift_days_day_of_week CHECK (day_of_week BETWEEN 1 AND 7),
    -- A working day has hours, and a free day has none.
    CONSTRAINT chk_shift_days_hours CHECK (
        CASE WHEN is_working_day
            THEN start_time IS NOT NULL AND end_time IS NOT NULL AND crosses_midnight = (end_time <= start_time)
            ELSE start_time IS NULL AND end_time IS NULL AND NOT crosses_midnight
        END
    ),
    -- Every weekday only once. This is checked at the end of the transaction, so you can replace the whole week in one step.
    CONSTRAINT uk_shift_days_day UNIQUE (shift_id, day_of_week) DEFERRABLE INITIALLY DEFERRED
);
