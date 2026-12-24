package com.hrms.identity.dto.permission;

import com.hrms.identity.model.Permission;

import java.util.LinkedHashMap;
import java.util.Map;

public final class PermissionResponseDto {
    private PermissionResponseDto() {}

    public static Map<String, Object> from(Permission permission) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", permission.getId());
        data.put("name", permission.getName());
        data.put("code", permission.getCode());
        data.put("description", permission.getDescription());
        data.put("module", permission.getModule());
        data.put("action", permission.getAction());
        data.put("is_active", permission.getIsActive());
        data.put("created_at", permission.getCreatedAt());
        data.put("updated_at", permission.getUpdatedAt());
        return data;
    }
}
