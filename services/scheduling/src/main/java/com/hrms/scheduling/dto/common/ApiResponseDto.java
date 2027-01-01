package com.hrms.scheduling.dto.common;

import org.springframework.data.domain.Page;

import java.util.LinkedHashMap;
import java.util.Map;

public final class ApiResponseDto {
    private ApiResponseDto() {}

    public static Map<String, Object> success(int status, String message, Object data) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", status);
        response.put("message", message);
        response.put("data", data);
        return response;
    }

    public static Map<String, Object> successPage(String message, Page<?> rows) {
        Map<String, Object> response = success(200, message, rows.getContent());
        response.put("page", Map.of(
                "number", rows.getNumber(),
                "size", rows.getSize(),
                "total_elements", rows.getTotalElements(),
                "total_pages", rows.getTotalPages()));
        return response;
    }

    public static Map<String, Object> failure(int status, String message, Map<String, String> errors) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", status);
        response.put("message", message);
        if (errors != null && !errors.isEmpty()) {
            response.put("errors", errors);
        }
        return response;
    }
}
