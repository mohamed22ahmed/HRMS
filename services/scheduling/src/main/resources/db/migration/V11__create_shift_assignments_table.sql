-- Who works which shift. Either on one day, or for a longer period.
--   One day:         shift_date and effective_from are this day, effective_to is empty.
--   A longer period: shift_date is empty. If effective_to is empty too, it just goes on.
CREATE TABLE shift_assignments (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    shift_id UUID NOT NULL,
    employee_id UUID NOT NULL, -- from the employee service, so there's no foreign key
    shift_date DATE,
    effective_from DATE NOT NULL,
    effective_to DATE,
    created_by UUID,
    updated_by UUID,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_shift_assignments_shift FOREIGN KEY (tenant_id, shift_id) REFERENCES shifts (tenant_id, id),
    CONSTRAINT chk_shift_assignments_dates CHECK (
        CASE WHEN shift_date IS NULL
            THEN effective_to IS NULL OR effective_to >= effective_from
            ELSE effective_from = shift_date AND effective_to IS NULL
        END
    ),
    -- Nobody has two shifts on the same day, or two periods at the same time. A single day inside a period is fine, it counts more.
    -- This is checked at the end of the transaction, so two people can swap their shifts in one step.
    CONSTRAINT uk_shift_assignments_day UNIQUE (tenant_id, employee_id, shift_date) DEFERRABLE INITIALLY DEFERRED,
    CONSTRAINT ex_shift_assignments_overlap EXCLUDE USING gist (
        tenant_id WITH =, employee_id WITH =, daterange(effective_from, effective_to, '[]') WITH &&
    ) WHERE (shift_date IS NULL) DEFERRABLE INITIALLY DEFERRED,
    -- Other tables point to both columns, so nobody can use an assigned shift of another company.
    CONSTRAINT uk_shift_assignments_tenant_id_id UNIQUE (tenant_id, id)
);

CREATE INDEX idx_shift_assignments_employee_id ON shift_assignments (tenant_id, employee_id, effective_from);
CREATE INDEX idx_shift_assignments_shift_id ON shift_assignments (shift_id);
