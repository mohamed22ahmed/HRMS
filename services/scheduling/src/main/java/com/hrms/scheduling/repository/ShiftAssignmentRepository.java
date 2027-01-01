package com.hrms.scheduling.repository;

import com.hrms.scheduling.entity.ShiftAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ShiftAssignmentRepository extends JpaRepository<ShiftAssignment, UUID> {
}
