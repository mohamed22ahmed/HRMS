package com.hrms.scheduling.repository;

import com.hrms.scheduling.entity.ShiftBreak;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ShiftBreakRepository extends JpaRepository<ShiftBreak, UUID> {
}
