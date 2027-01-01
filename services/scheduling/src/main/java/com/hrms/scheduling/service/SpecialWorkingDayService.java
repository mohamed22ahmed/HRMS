package com.hrms.scheduling.service;

import com.hrms.scheduling.dto.specialworkingday.SpecialWorkingDayRequestDto;
import com.hrms.scheduling.dto.specialworkingday.SpecialWorkingDayResponseDto;
import com.hrms.scheduling.entity.SpecialWorkingDay;
import com.hrms.scheduling.enums.EventType;
import com.hrms.scheduling.event.Outbox;
import com.hrms.scheduling.exception.BadRequestException;
import com.hrms.scheduling.exception.ConflictException;
import com.hrms.scheduling.exception.ResourceNotFoundException;
import com.hrms.scheduling.mapper.SpecialWorkingDayMapper;
import com.hrms.scheduling.repository.SpecialWorkingDayRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

// The rules are here. Everything in one method is saved together, or not at all.
@Service
@RequiredArgsConstructor
public class SpecialWorkingDayService {
    private final SpecialWorkingDayRepository specialWorkingDayRepository;
    private final Outbox outbox;

    @Transactional(readOnly = true)
    public Page<SpecialWorkingDayResponseDto> getSpecialWorkingDays(Pageable page) {
        return specialWorkingDayRepository.findAll(page).map(SpecialWorkingDayMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public SpecialWorkingDayResponseDto show(UUID id) {
        return SpecialWorkingDayMapper.toResponse(find(id));
    }

    @Transactional
    public SpecialWorkingDayResponseDto store(SpecialWorkingDayRequestDto request) {
        checkHours(request);
        if (specialWorkingDayRepository.existsByDate(request.date())) {
            throw new ConflictException("There is already a special working day on this date");
        }

        SpecialWorkingDay day = save(request, new SpecialWorkingDay());
        outbox.save(EventType.SPECIAL_WORKING_DAY_CREATED, day.getId());
        return SpecialWorkingDayMapper.toResponse(day);
    }

    @Transactional
    public SpecialWorkingDayResponseDto update(UUID id, SpecialWorkingDayRequestDto request) {
        SpecialWorkingDay day = find(id);
        checkHours(request);
        if (specialWorkingDayRepository.existsByDateAndIdNot(request.date(), id)) {
            throw new ConflictException("There is already a special working day on this date");
        }

        return SpecialWorkingDayMapper.toResponse(save(request, day));
    }

    @Transactional
    public void delete(UUID id) {
        specialWorkingDayRepository.delete(find(id));
    }

    // Also "not found" when it belongs to another company.
    private SpecialWorkingDay find(UUID id) {
        return specialWorkingDayRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Special working day not found"));
    }

    private static void checkHours(SpecialWorkingDayRequestDto request) {
        if (!request.endTime().isAfter(request.startTime())) {
            throw new BadRequestException("The end time must be after the start time");
        }
    }

    // With the flush, the company and the dates are already in the answer.
    private SpecialWorkingDay save(SpecialWorkingDayRequestDto request, SpecialWorkingDay day) {
        SpecialWorkingDayMapper.copy(request, day);
        return specialWorkingDayRepository.saveAndFlush(day);
    }
}
