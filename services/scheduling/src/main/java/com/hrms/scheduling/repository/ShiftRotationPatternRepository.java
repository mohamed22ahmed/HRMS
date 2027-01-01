package com.hrms.scheduling.repository;

import com.hrms.scheduling.entity.ShiftRotationPattern;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ShiftRotationPatternRepository extends JpaRepository<ShiftRotationPattern, UUID> {
}
