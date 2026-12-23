package com.hrms.identity.controller;

import com.hrms.identity.dto.common.ApiResponseDto;
import com.hrms.identity.dto.tenant.TenantRequestDto;
import com.hrms.identity.dto.tenant.TenantResponseDto;
import com.hrms.identity.dto.user.UserRequestDto;
import com.hrms.identity.dto.user.UserResponseDto;
import com.hrms.identity.model.Tenant;
import com.hrms.identity.model.User;
import com.hrms.identity.service.TenantService;
import com.hrms.identity.service.UserService;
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
@RequestMapping("/api/v1/users")
@CrossOrigin("*")
public class UserController {
    @Autowired
    private UserService userService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> index() {
        List<User> users = userService.getUsers();
        return ResponseEntity.ok(ApiResponseDto.successList(200, "Users retrieved successfully", users, UserResponseDto::from));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> show(@PathVariable UUID id) {
        User user = userService.show(id);
        return ResponseEntity.ok(ApiResponseDto.success(200, "User retrieved successfully", UserResponseDto.from(user)));
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> save(@Validated({Default.class, UserRequestDto.Create.class}) @RequestBody UserRequestDto request) {
        User user = userService.store(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponseDto.success(201, "User created successfully", UserResponseDto.from(user)));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Map<String, Object>> update(@PathVariable UUID id, @RequestBody UserRequestDto request) {
        User user = userService.update(id, request);
        return ResponseEntity.ok(ApiResponseDto.success(200, "User updated successfully", UserResponseDto.from(user)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable UUID id) {
        userService.delete(id);
        return ResponseEntity.ok(ApiResponseDto.success(200, "User deleted successfully", Map.of("id", id)));
    }
}
