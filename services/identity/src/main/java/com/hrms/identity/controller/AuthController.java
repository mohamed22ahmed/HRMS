package com.hrms.identity.controller;

import com.hrms.identity.dto.common.ApiResponseDto;
import com.hrms.identity.model.User;
import com.hrms.identity.repository.UserRepository;
import com.hrms.identity.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService authService;
    private final UserRepository users;

    public AuthController(AuthService authService, UserRepository users) { this.authService = authService; this.users = users; }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(ApiResponseDto.success(200, "Login successful", authService.login(request.email(), request.password())));
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> me(org.springframework.security.core.Authentication authentication) {
        User user = users.findById(java.util.UUID.fromString(authentication.getName())).orElseThrow();
        return ResponseEntity.ok(ApiResponseDto.success(200, "Current user", com.hrms.identity.dto.user.UserResponseDto.from(user)));
    }

    public record LoginRequest(String email, String password) {}
}
