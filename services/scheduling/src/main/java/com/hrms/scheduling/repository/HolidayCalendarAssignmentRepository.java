package com.hrms.scheduling.repository;

import com.hrms.scheduling.entity.HolidayCalendarAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface HolidayCalendarAssignmentRepository extends JpaRepository<HolidayCalendarAssignment, UUID> {
}
