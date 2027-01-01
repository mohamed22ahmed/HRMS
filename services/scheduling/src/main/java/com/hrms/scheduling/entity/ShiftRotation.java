package com.hrms.scheduling.entity;

import com.hrms.scheduling.enums.RotationType;
import com.hrms.scheduling.enums.Status;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

// A round of shifts that comes again and again, for example two mornings, two evenings, one night and one day off.
@Entity
@Table(name = "shift_rotations")
@Getter
@Setter
public class ShiftRotation extends BaseEntity {
    @Column(nullable = false, length = 150)
    private String name;

    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "rotation_type", nullable = false, length = 20)
    private RotationType rotationType;

    @Column(name = "cycle_length", nullable = false)
    private int cycleLength; // how many days one round takes

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status = Status.ACTIVE;

    @OneToMany(mappedBy = "rotation", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("cycleDay")
    private List<ShiftRotationPattern> pattern = new ArrayList<>();

    // Replaces the whole pattern.
    public void setPattern(List<ShiftRotationPattern> newPattern) {
        newPattern.forEach(day -> day.setRotation(this));
        pattern.clear();
        pattern.addAll(newPattern);
    }
}
