-- PostgreSQL needs this extension for the rule about two schedules at the same time.
CREATE EXTENSION IF NOT EXISTS btree_gist WITH SCHEMA public;

-- Who follows which schedule, and from when until when.
CREATE TABLE work_schedule_assignments (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    schedule_id UUID NOT NULL,
    employee_id UUID NOT NULL, -- from the employee service, so there's no foreign key
    effective_from DATE NOT NULL,
    effective_to DATE, -- the last day. Empty means that it just goes on
    created_by UUID,
    updated_by UUID,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_work_schedule_assignments_schedule FOREIGN KEY (tenant_id, schedule_id) REFERENCES work_schedules (tenant_id, id),
    CONSTRAINT chk_work_schedule_assignments_dates CHECK (effective_to >= effective_from),
    -- Nobody follows two schedules at the same time. This is checked at the end of the transaction,
    -- so you can end the old one and add the new one in one step.
    CONSTRAINT ex_work_schedule_assignments_overlap EXCLUDE USING gist (
        tenant_id WITH =, employee_id WITH =, daterange(effective_from, effective_to, '[]') WITH &&
    ) DEFERRABLE INITIALLY DEFERRED
);

CREATE INDEX idx_work_schedule_assignments_employee_id ON work_schedule_assignments (tenant_id, employee_id, effective_from);
CREATE INDEX idx_work_schedule_assignments_schedule_id ON work_schedule_assignments (schedule_id);
