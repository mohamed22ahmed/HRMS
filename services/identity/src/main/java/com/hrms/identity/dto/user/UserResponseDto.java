package com.hrms.identity.dto.user;

import com.hrms.identity.model.User;

import java.util.LinkedHashMap;
import java.util.Map;

public final class UserResponseDto {
    private UserResponseDto() {}

    public static Map<String, Object> from(User user) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", user.getId());
        data.put("tenant_id", user.getTenant() == null ? null : user.getTenant().getId());
        data.put("first_name", user.getFirstName());
        data.put("last_name", user.getLastName());
        data.put("email", user.getEmail());
        data.put("phone", user.getPhone());
        data.put("avatar", user.getAvatar());
        data.put("user_type", user.getUserType());
        data.put("status", user.getStatus());
        data.put("is_verified", user.getIsVerified());
        data.put("verified_at", user.getVerifiedAt());
        data.put("last_login_at", user.getLastLoginAt());
        data.put("password_changed_at", user.getPasswordChangedAt());
        data.put("created_at", user.getCreatedAt());
        data.put("updated_at", user.getUpdatedAt());
        return data;
    }
}
