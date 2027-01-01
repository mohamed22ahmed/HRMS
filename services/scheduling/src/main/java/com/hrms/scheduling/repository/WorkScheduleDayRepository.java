package com.hrms.scheduling.repository;

import com.hrms.scheduling.entity.WorkScheduleDay;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface WorkScheduleDayRepository extends JpaRepository<WorkScheduleDay, UUID> {
}
