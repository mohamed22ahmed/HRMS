package com.hrms.scheduling.dto.employee;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.UUID;

public record BranchDto(
        UUID id,
        @JsonProperty("tenant_id") UUID tenantId) {
}
