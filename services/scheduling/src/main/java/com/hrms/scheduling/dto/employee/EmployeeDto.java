package com.hrms.scheduling.dto.employee;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.UUID;

// What we need from the employee service. It sends more, and we ignore the rest.
public record EmployeeDto(
        UUID id,
        @JsonProperty("tenant_id") UUID tenantId,
        @JsonProperty("department_id") UUID departmentId, // null when the employee has no department
        @JsonProperty("employment_status") String employmentStatus) {
}
