package com.hrms.scheduling.repository;

import com.hrms.scheduling.entity.ShiftDay;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ShiftDayRepository extends JpaRepository<ShiftDay, UUID> {
}
