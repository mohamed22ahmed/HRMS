package com.hrms.scheduling.mapper;

import com.hrms.scheduling.dto.specialworkingday.SpecialWorkingDayRequestDto;
import com.hrms.scheduling.dto.specialworkingday.SpecialWorkingDayResponseDto;
import com.hrms.scheduling.entity.SpecialWorkingDay;

// From the request to the entity, and from the entity to the answer.
public final class SpecialWorkingDayMapper {
    private SpecialWorkingDayMapper() {}

    public static void copy(SpecialWorkingDayRequestDto request, SpecialWorkingDay day) {
        day.setDate(request.date());
        day.setName(request.name());
        day.setStartTime(request.startTime());
        day.setEndTime(request.endTime());
        day.setDescription(request.description());
    }

    public static SpecialWorkingDayResponseDto toResponse(SpecialWorkingDay day) {
        return new SpecialWorkingDayResponseDto(
                day.getId(),
                day.getTenantId(),
                day.getDate(),
                day.getName(),
                day.getStartTime(),
                day.getEndTime(),
                day.getDescription(),
                day.getCreatedBy(),
                day.getUpdatedBy(),
                day.getCreatedAt(),
                day.getUpdatedAt());
    }
}
