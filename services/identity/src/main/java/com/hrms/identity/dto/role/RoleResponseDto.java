package com.hrms.identity.dto.role;

import com.hrms.identity.model.Role;

import java.util.LinkedHashMap;
import java.util.Map;

public final class RoleResponseDto {
    private RoleResponseDto() {}

    public static Map<String, Object> from(Role role) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", role.getId());
        data.put("tenant_id", role.getTenant() == null ? null : role.getTenant().getId());
        data.put("name", role.getName());
        data.put("code", role.getCode());
        data.put("description", role.getDescription());
        data.put("is_active", role.getIsActive());
        data.put("created_at", role.getCreatedAt());
        data.put("updated_at", role.getUpdatedAt());
        return data;
    }
}
