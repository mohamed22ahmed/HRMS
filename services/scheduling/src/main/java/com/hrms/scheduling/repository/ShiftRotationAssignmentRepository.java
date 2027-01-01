package com.hrms.scheduling.repository;

import com.hrms.scheduling.entity.ShiftRotationAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ShiftRotationAssignmentRepository extends JpaRepository<ShiftRotationAssignment, UUID> {
}
