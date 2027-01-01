package com.hrms.scheduling.entity;

import com.hrms.scheduling.enums.SwapStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

// Two people want to swap their shifts. If the answer is yes, only the employee changes in the two assignments.
@Entity
@Table(name = "shift_swap_requests")
@Getter
@Setter
public class ShiftSwapRequest extends BaseEntity {
    @Column(name = "requester_employee_id", nullable = false, updatable = false)
    private UUID requesterEmployeeId;

    @Column(name = "target_employee_id", nullable = false, updatable = false)
    private UUID targetEmployeeId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "requester_assignment_id", nullable = false, updatable = false)
    private ShiftAssignment requesterAssignment;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "target_assignment_id", nullable = false, updatable = false)
    private ShiftAssignment targetAssignment;

    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SwapStatus status = SwapStatus.PENDING;

    @Column(name = "approved_by")
    private UUID approvedBy; // the user who said yes
}
