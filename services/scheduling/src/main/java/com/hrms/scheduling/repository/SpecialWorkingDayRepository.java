package com.hrms.scheduling.repository;

import com.hrms.scheduling.entity.SpecialWorkingDay;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.UUID;

// No company in here: Hibernate adds it to every query.
public interface SpecialWorkingDayRepository extends JpaRepository<SpecialWorkingDay, UUID> {
    boolean existsByDate(LocalDate date);

    boolean existsByDateAndIdNot(LocalDate date, UUID id);
}
