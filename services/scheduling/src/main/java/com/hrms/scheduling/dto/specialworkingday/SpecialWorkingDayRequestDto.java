package com.hrms.scheduling.dto.specialworkingday;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

public record SpecialWorkingDayRequestDto(
        @NotNull LocalDate date,
        @NotBlank @Size(max = 150) String name,
        @NotNull LocalTime startTime,
        @NotNull LocalTime endTime,
        @Size(max = 1000) String description) {
}
