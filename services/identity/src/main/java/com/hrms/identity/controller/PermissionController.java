package com.hrms.identity.controller;

import com.hrms.identity.dto.common.ApiResponseDto;
import com.hrms.identity.dto.permission.PermissionRequestDto;
import com.hrms.identity.dto.permission.PermissionResponseDto;
import com.hrms.identity.model.Permission;
import com.hrms.identity.service.PermissionService;
import jakarta.validation.groups.Default;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/permissions")
@CrossOrigin("*")
public class PermissionController {
    @Autowired
    private PermissionService permissionService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> index() {
        List<Permission> permissions = permissionService.getPermissions();
        return ResponseEntity.ok(ApiResponseDto.successList(200, "Permissions retrieved successfully", permissions, PermissionResponseDto::from));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> show(@PathVariable UUID id) {
        Permission permission = permissionService.show(id);
        return ResponseEntity.ok(ApiResponseDto.success(200, "Permission retrieved successfully", PermissionResponseDto.from(permission)));
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> save(@Validated({Default.class, PermissionRequestDto.Create.class}) @RequestBody PermissionRequestDto request) {
        Permission permission = permissionService.store(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponseDto.success(201, "Permission created successfully", PermissionResponseDto.from(permission)));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Map<String, Object>> update(@PathVariable UUID id, @RequestBody PermissionRequestDto request) {
        Permission permission = permissionService.update(id, request);
        return ResponseEntity.ok(ApiResponseDto.success(200, "Permission updated successfully", PermissionResponseDto.from(permission)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable UUID id) {
        permissionService.delete(id);
        return ResponseEntity.ok(ApiResponseDto.success(200, "Permission deleted successfully", Map.of("id", id)));
    }
}
