package com.hrms.scheduling.repository;

import com.hrms.scheduling.entity.HolidayCalendar;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface HolidayCalendarRepository extends JpaRepository<HolidayCalendar, UUID> {
}
