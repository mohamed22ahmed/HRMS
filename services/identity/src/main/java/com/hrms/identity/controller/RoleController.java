package com.hrms.identity.controller;

import com.hrms.identity.dto.common.ApiResponseDto;
import com.hrms.identity.dto.role.RoleRequestDto;
import com.hrms.identity.dto.role.RoleResponseDto;
import com.hrms.identity.model.Role;
import com.hrms.identity.service.RoleService;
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
@RequestMapping("/api/v1/roles")
@CrossOrigin("*")
public class RoleController {
    @Autowired
    private RoleService roleService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> index() {
        List<Role> roles = roleService.getRoles();
        return ResponseEntity.ok(ApiResponseDto.successList(200, "Roles retrieved successfully", roles, RoleResponseDto::from));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> show(@PathVariable UUID id) {
        Role role = roleService.show(id);
        return ResponseEntity.ok(ApiResponseDto.success(200, "Role retrieved successfully", RoleResponseDto.from(role)));
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> save(@Validated({Default.class, RoleRequestDto.Create.class}) @RequestBody RoleRequestDto request) {
        Role role = roleService.store(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponseDto.success(201, "Role created successfully", RoleResponseDto.from(role)));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Map<String, Object>> update(@PathVariable UUID id, @RequestBody RoleRequestDto request) {
        Role role = roleService.update(id, request);
        return ResponseEntity.ok(ApiResponseDto.success(200, "Role updated successfully", RoleResponseDto.from(role)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable UUID id) {
        roleService.delete(id);
        return ResponseEntity.ok(ApiResponseDto.success(200, "Role deleted successfully", Map.of("id", id)));
    }
}
