-- The breaks of a shift, paid or unpaid.
CREATE TABLE shift_breaks (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    shift_id UUID NOT NULL,
    name VARCHAR(150) NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL, -- in a night shift, a break can end after midnight
    is_paid BOOLEAN NOT NULL,
    created_by UUID,
    updated_by UUID,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_shift_breaks_shift FOREIGN KEY (tenant_id, shift_id) REFERENCES shifts (tenant_id, id),
    CONSTRAINT chk_shift_breaks_times CHECK (end_time <> start_time)
);

CREATE INDEX idx_shift_breaks_shift_id ON shift_breaks (shift_id);
