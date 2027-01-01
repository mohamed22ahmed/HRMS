package com.hrms.scheduling.entity;

import com.hrms.scheduling.enums.Status;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.ZoneId;

// A list of holidays with a name, for example "Egypt".
@Entity
@Table(name = "holiday_calendars")
@Getter
@Setter
public class HolidayCalendar extends BaseEntity {
    @Column(nullable = false, length = 150)
    private String name;

    private String description;

    @Column(nullable = false, length = 100)
    private ZoneId timezone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status = Status.ACTIVE;
}
