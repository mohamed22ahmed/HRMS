-- Which shift comes on which day of the round.
CREATE TABLE shift_rotation_patterns (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    rotation_id UUID NOT NULL,
    cycle_day INTEGER NOT NULL, -- the first day of the round is 1
    shift_id UUID,
    is_day_off BOOLEAN NOT NULL,
    created_by UUID,
    updated_by UUID,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_shift_rotation_patterns_rotation FOREIGN KEY (tenant_id, rotation_id) REFERENCES shift_rotations (tenant_id, id),
    CONSTRAINT fk_shift_rotation_patterns_shift FOREIGN KEY (tenant_id, shift_id) REFERENCES shifts (tenant_id, id),
    CONSTRAINT chk_shift_rotation_patterns_cycle_day CHECK (cycle_day > 0),
    -- A day off has no shift, and every other day has one.
    CONSTRAINT chk_shift_rotation_patterns_day_off CHECK (is_day_off = (shift_id IS NULL)),
    -- Every day of the round only once. This is checked at the end of the transaction, so you can replace the whole pattern in one step.
    CONSTRAINT uk_shift_rotation_patterns_cycle_day UNIQUE (rotation_id, cycle_day) DEFERRABLE INITIALLY DEFERRED
);

CREATE INDEX idx_shift_rotation_patterns_shift_id ON shift_rotation_patterns (shift_id);
