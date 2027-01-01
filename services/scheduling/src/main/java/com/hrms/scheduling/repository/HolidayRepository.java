package com.hrms.scheduling.repository;

import com.hrms.scheduling.entity.Holiday;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface HolidayRepository extends JpaRepository<Holiday, UUID> {
}
