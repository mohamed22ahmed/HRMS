package com.hrms.scheduling.repository;

import com.hrms.scheduling.entity.ShiftRotation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ShiftRotationRepository extends JpaRepository<ShiftRotation, UUID> {
}
