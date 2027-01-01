package com.hrms.scheduling.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

// Who works which shift. Either on one day, or for a longer period.
//   One day:         shiftDate and effectiveFrom are this day, effectiveTo is null.
//   A longer period: shiftDate is null. If effectiveTo is null too, it just goes on.
@Entity
@Table(name = "shift_assignments")
@Getter
@Setter
public class ShiftAssignment extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "shift_id", nullable = false)
    private Shift shift;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId; // a swap changes only this

    @Column(name = "shift_date")
    private LocalDate shiftDate;

    @Column(name = "effective_from", nullable = false)
    private LocalDate effectiveFrom;

    @Column(name = "effective_to")
    private LocalDate effectiveTo;
}
