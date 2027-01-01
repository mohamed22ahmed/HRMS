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

import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

// A normal week with a name, for example "Office hours".
@Entity
@Table(name = "work_schedules")
@Getter
@Setter
public class WorkSchedule extends BaseEntity {
    @Column(nullable = false, length = 150)
    private String name;

    private String description;

    @Column(nullable = false, length = 100)
    private ZoneId timezone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status = Status.ACTIVE;

    @OneToMany(mappedBy = "schedule", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dayOfWeek")
    private List<WorkScheduleDay> days = new ArrayList<>();

    // Replaces the whole week.
    public void setDays(List<WorkScheduleDay> newDays) {
        newDays.forEach(day -> day.setSchedule(this));
        days.clear();
        days.addAll(newDays);
    }
}
