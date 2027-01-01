package com.hrms.scheduling;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

// Our own token, until the login of the identity service has everything we need.
// The login sends the user, the email and the company. This class adds the employee, the roles and the permissions.
// It lives in the test folder, so it never gets to a server.
public class StubToken {
    static final String SECRET = "only-for-tests-and-your-own-computer";
    static final UUID USER = UUID.fromString("00000000-0000-7000-8000-0000000000aa");

    // The nine names from the API file.
    static final List<String> ALL_PERMISSIONS = List.of(
            "SCHEDULE_READ", "SCHEDULE_CREATE", "SCHEDULE_UPDATE", "SCHEDULE_DELETE",
            "SHIFT_MANAGE", "SHIFT_ASSIGN", "SHIFT_SWAP_APPROVE",
            "HOLIDAY_MANAGE", "HOLIDAY_ASSIGN");

    // Two tokens for Postman. They work for eight hours.
    static void print() {
        UUID company = UUID.fromString("00000000-0000-7000-8000-00000000000a");
        UUID nadia = UUID.fromString("00000000-0000-7000-8000-000000000001");
        UUID karim = UUID.fromString("00000000-0000-7000-8000-000000000002");

        System.out.println();
        System.out.println("Nadia from HR, she may do everything:");
        System.out.println(create(company, nadia, "HR_MANAGER", ALL_PERMISSIONS));
        System.out.println();
        System.out.println("Karim, an employee without permissions:");
        System.out.println(create(company, karim, "EMPLOYEE", List.of()));
    }

    public static String create(UUID company, UUID employee, String role, List<String> permissions) {
        return sign(SECRET, login(company, Duration.ofHours(8))
                .claim("employee_id", employee.toString())
                .claim("roles", List.of(role))
                .claim("permissions", permissions)
                .build());
    }

    // Exactly what AuthService puts into the token today.
    static JwtClaimsSet.Builder login(UUID company, Duration validFor) {
        Instant now = Instant.now();
        return JwtClaimsSet.builder()
                .issuer("hrms-identity")
                .issuedAt(now)
                .expiresAt(now.plus(validFor))
                .subject(USER.toString())
                .claim("email", "somebody@hrms.test")
                .claim("tenant_id", company.toString());
    }

    static String sign(String secret, JwtClaimsSet claims) {
        SecretKeySpec key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        return NimbusJwtEncoder.withSecretKey(key).algorithm(MacAlgorithm.HS256).build()
                .encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();
    }
}
