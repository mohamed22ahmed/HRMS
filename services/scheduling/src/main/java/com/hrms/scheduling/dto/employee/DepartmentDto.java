package com.hrms.scheduling.dto.employee;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.UUID;

public record DepartmentDto(
        UUID id,
        @JsonProperty("tenant_id") UUID tenantId,
        @JsonProperty("branch_id") UUID branchId) { // null when the department has no branch
}
