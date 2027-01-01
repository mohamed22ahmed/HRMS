package com.hrms.scheduling.security;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.Optional;
import java.util.UUID;

// Who is asking? The answers come from the token, never from the request.
public final class CurrentUser {
    private CurrentUser() {}

    public static Optional<UUID> id() {
        return token().map(jwt -> UUID.fromString(jwt.getSubject()));
    }

    public static Optional<UUID> tenantId() {
        return token().map(jwt -> UUID.fromString(jwt.getClaimAsString("tenant_id")));
    }

    // Empty when this user is not an employee.
    public static Optional<UUID> employeeId() {
        return token().map(jwt -> jwt.getClaimAsString("employee_id")).map(UUID::fromString);
    }

    public static Optional<Jwt> token() {
        return SecurityContextHolder.getContext().getAuthentication() instanceof JwtAuthenticationToken authentication
                ? Optional.of(authentication.getToken())
                : Optional.empty();
    }
}
