package com.hrms.scheduling.config;

import com.hrms.scheduling.StubToken;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;

class SecurityConfigTest {

    // Docker Compose starts the whole project, also when nobody has set JWT_SECRET yet.
    @Test
    void withoutASecretTheServiceStartsButNobodyGetsIn() {
        JwtDecoder decoder = new SecurityConfig().jwtDecoder("");
        String token = StubToken.create(UUID.randomUUID(), UUID.randomUUID(), "HR_MANAGER", List.of("SCHEDULE_READ"));

        assertThrows(JwtException.class, () -> decoder.decode(token));
    }

    @Test
    void aShortSecretIsAMistake() {
        assertThrows(IllegalStateException.class, () -> new SecurityConfig().jwtDecoder("too short"));
    }
}
