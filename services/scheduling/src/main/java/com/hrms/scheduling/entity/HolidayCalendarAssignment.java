package com.hrms.scheduling.entity;

import com.hrms.scheduling.enums.AssignmentType;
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

// Which branch, department or employee follows which calendar.
@Entity
@Table(name = "holiday_calendar_assignments")
@Getter
@Setter
public class HolidayCalendarAssignment extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "calendar_id", nullable = false)
    private HolidayCalendar calendar;

    @Enumerated(EnumType.STRING)
    @Column(name = "assignment_type", nullable = false, length = 20)
    private AssignmentType assignmentType;

    @Column(name = "assignment_reference_id", nullable = false)
    private UUID assignmentReferenceId; // the id of the branch, the department or the employee
}
