-- Which branch, department or employee follows which calendar.
CREATE TABLE holiday_calendar_assignments (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    calendar_id UUID NOT NULL,
    assignment_type VARCHAR(20) NOT NULL,
    assignment_reference_id UUID NOT NULL, -- the id of the branch, the department or the employee
    created_by UUID,
    updated_by UUID,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_holiday_calendar_assignments_calendar FOREIGN KEY (tenant_id, calendar_id) REFERENCES holiday_calendars (tenant_id, id),
    CONSTRAINT chk_holiday_calendar_assignments_type CHECK (assignment_type IN ('BRANCH', 'DEPARTMENT', 'EMPLOYEE')),
    -- Each of them follows only one calendar.
    CONSTRAINT uk_holiday_calendar_assignments_reference UNIQUE (tenant_id, assignment_type, assignment_reference_id)
);

CREATE INDEX idx_holiday_calendar_assignments_calendar_id ON holiday_calendar_assignments (calendar_id);
