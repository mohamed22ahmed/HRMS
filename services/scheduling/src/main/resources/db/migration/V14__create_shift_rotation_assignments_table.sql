-- Who follows which rotation. The round starts on start_date with day 1.
CREATE TABLE shift_rotation_assignments (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    rotation_id UUID NOT NULL,
    employee_id UUID NOT NULL, -- from the employee service, so there's no foreign key
    start_date DATE NOT NULL,
    end_date DATE, -- the last day. Empty means that it just goes on
    created_by UUID,
    updated_by UUID,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_shift_rotation_assignments_rotation FOREIGN KEY (tenant_id, rotation_id) REFERENCES shift_rotations (tenant_id, id),
    CONSTRAINT chk_shift_rotation_assignments_dates CHECK (end_date >= start_date),
    -- Nobody follows two rotations at the same time. This is checked at the end of the transaction,
    -- so you can end the old one and add the new one in one step.
    CONSTRAINT ex_shift_rotation_assignments_overlap EXCLUDE USING gist (
        tenant_id WITH =, employee_id WITH =, daterange(start_date, end_date, '[]') WITH &&
    ) DEFERRABLE INITIALLY DEFERRED
);

CREATE INDEX idx_shift_rotation_assignments_employee_id ON shift_rotation_assignments (tenant_id, employee_id, start_date);
CREATE INDEX idx_shift_rotation_assignments_rotation_id ON shift_rotation_assignments (rotation_id);
