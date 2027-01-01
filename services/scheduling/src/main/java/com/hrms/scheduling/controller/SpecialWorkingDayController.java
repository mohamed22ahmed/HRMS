package com.hrms.scheduling.controller;

import com.hrms.scheduling.dto.common.ApiResponseDto;
import com.hrms.scheduling.dto.specialworkingday.SpecialWorkingDayRequestDto;
import com.hrms.scheduling.dto.specialworkingday.SpecialWorkingDayResponseDto;
import com.hrms.scheduling.service.SpecialWorkingDayService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

// The first real feature, and the pattern for the others. The controller only takes the request and sends the answer.
@RestController
@RequestMapping("/api/v1/special-working-days")
@RequiredArgsConstructor
public class SpecialWorkingDayController {
    private final SpecialWorkingDayService specialWorkingDayService;

    @GetMapping
    @PreAuthorize("hasAuthority('SCHEDULE_READ')")
    public ResponseEntity<Map<String, Object>> index(@PageableDefault(size = 20, sort = "date") Pageable page) {
        return ResponseEntity.ok(ApiResponseDto.successPage(
                "Special working days retrieved successfully", specialWorkingDayService.getSpecialWorkingDays(page)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('SCHEDULE_READ')")
    public ResponseEntity<Map<String, Object>> show(@PathVariable UUID id) {
        SpecialWorkingDayResponseDto day = specialWorkingDayService.show(id);
        return ResponseEntity.ok(ApiResponseDto.success(200, "Special working day retrieved successfully", day));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('SCHEDULE_CREATE')")
    public ResponseEntity<Map<String, Object>> save(@Valid @RequestBody SpecialWorkingDayRequestDto request) {
        SpecialWorkingDayResponseDto day = specialWorkingDayService.store(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDto.success(201, "Special working day created successfully", day));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('SCHEDULE_UPDATE')")
    public ResponseEntity<Map<String, Object>> update(
            @PathVariable UUID id, @Valid @RequestBody SpecialWorkingDayRequestDto request) {
        SpecialWorkingDayResponseDto day = specialWorkingDayService.update(id, request);
        return ResponseEntity.ok(ApiResponseDto.success(200, "Special working day updated successfully", day));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('SCHEDULE_DELETE')")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable UUID id) {
        specialWorkingDayService.delete(id);
        return ResponseEntity.ok(ApiResponseDto.success(200, "Special working day deleted successfully", Map.of("id", id)));
    }
}
