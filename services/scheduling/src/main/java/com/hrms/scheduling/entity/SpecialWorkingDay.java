package com.hrms.scheduling.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

// A free day on which the whole company works, for example a Saturday for the stock count.
@Entity
@Table(name = "special_working_days")
@Getter
@Setter
public class SpecialWorkingDay extends BaseEntity {
    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    private String description;
}
