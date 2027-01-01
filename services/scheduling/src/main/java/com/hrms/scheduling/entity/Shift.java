package com.hrms.scheduling.entity;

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

import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

// One kind of shift, for example "Night", from 22:00 to 06:00.
@Entity
@Table(name = "shifts")
@Getter
@Setter
public class Shift extends BaseEntity {
    @Column(nullable = false, length = 150)
    private String name;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    @Column(nullable = false, length = 100)
    private ZoneId timezone;

    @Column(name = "crosses_midnight", nullable = false)
    private boolean crossesMidnight; // true when the end isn't later than the start

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status = Status.ACTIVE;

    @OneToMany(mappedBy = "shift", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dayOfWeek")
    private List<ShiftDay> days = new ArrayList<>();

    @OneToMany(mappedBy = "shift", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("startTime")
    private List<ShiftBreak> breaks = new ArrayList<>();

    // Replaces the whole week.
    public void setDays(List<ShiftDay> newDays) {
        newDays.forEach(day -> day.setShift(this));
        days.clear();
        days.addAll(newDays);
    }

    // Replaces all the breaks.
    public void setBreaks(List<ShiftBreak> newBreaks) {
        newBreaks.forEach(shiftBreak -> shiftBreak.setShift(this));
        breaks.clear();
        breaks.addAll(newBreaks);
    }
}
