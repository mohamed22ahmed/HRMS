package com.hrms.scheduling.repository;

import com.hrms.scheduling.entity.WorkScheduleAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface WorkScheduleAssignmentRepository extends JpaRepository<WorkScheduleAssignment, UUID> {
}
