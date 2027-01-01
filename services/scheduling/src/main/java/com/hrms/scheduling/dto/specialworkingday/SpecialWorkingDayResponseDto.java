package com.hrms.scheduling.dto.specialworkingday;

import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class) // start_time, like the answers of the other two services
public record SpecialWorkingDayResponseDto(
        UUID id,
        UUID tenantId,
        LocalDate date,
        String name,
        LocalTime startTime,
        LocalTime endTime,
        String description,
        UUID createdBy,
        UUID updatedBy,
        Instant createdAt,
        Instant updatedAt) {
}
