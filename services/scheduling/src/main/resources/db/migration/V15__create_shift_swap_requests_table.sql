-- Two people want to swap their shifts. If the answer is yes, only the employee changes in the two assignments.
CREATE TABLE shift_swap_requests (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    requester_employee_id UUID NOT NULL,
    target_employee_id UUID NOT NULL,
    requester_assignment_id UUID NOT NULL,
    target_assignment_id UUID NOT NULL,
    reason TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    approved_by UUID, -- the user who said yes
    created_by UUID,
    updated_by UUID,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_shift_swap_requests_requester_assignment FOREIGN KEY (tenant_id, requester_assignment_id) REFERENCES shift_assignments (tenant_id, id),
    CONSTRAINT fk_shift_swap_requests_target_assignment FOREIGN KEY (tenant_id, target_assignment_id) REFERENCES shift_assignments (tenant_id, id),
    CONSTRAINT chk_shift_swap_requests_status CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED', 'CANCELLED')),
    CONSTRAINT chk_shift_swap_requests_approved_by CHECK (status <> 'APPROVED' OR approved_by IS NOT NULL),
    -- Two different people, and two different shifts.
    CONSTRAINT chk_shift_swap_requests_people CHECK (requester_employee_id <> target_employee_id),
    CONSTRAINT chk_shift_swap_requests_shifts CHECK (requester_assignment_id <> target_assignment_id)
);

CREATE INDEX idx_shift_swap_requests_status ON shift_swap_requests (tenant_id, status);
CREATE INDEX idx_shift_swap_requests_requester_employee_id ON shift_swap_requests (tenant_id, requester_employee_id);
CREATE INDEX idx_shift_swap_requests_target_employee_id ON shift_swap_requests (tenant_id, target_employee_id);
CREATE INDEX idx_shift_swap_requests_requester_assignment_id ON shift_swap_requests (requester_assignment_id);
CREATE INDEX idx_shift_swap_requests_target_assignment_id ON shift_swap_requests (target_assignment_id);
