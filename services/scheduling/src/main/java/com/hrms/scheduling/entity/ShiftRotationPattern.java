package com.hrms.scheduling.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

// Which shift comes on which day of the round.
@Entity
@Table(name = "shift_rotation_patterns")
@Getter
@Setter
public class ShiftRotationPattern extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "rotation_id", nullable = false, updatable = false)
    private ShiftRotation rotation;

    @Column(name = "cycle_day", nullable = false)
    private int cycleDay; // the first day of the round is 1

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shift_id")
    private Shift shift; // null on a day off

    @Column(name = "is_day_off", nullable = false)
    private boolean dayOff;
}
