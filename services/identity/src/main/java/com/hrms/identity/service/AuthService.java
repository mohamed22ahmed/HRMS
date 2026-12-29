package com.hrms.identity.service;

import com.hrms.identity.model.User;
import com.hrms.identity.repository.UserRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder passwords;
    private final JwtEncoder jwtEncoder;

    public AuthService(UserRepository users, PasswordEncoder passwords, JwtEncoder jwtEncoder) {
        this.users = users;
        this.passwords = passwords;
        this.jwtEncoder = jwtEncoder;
    }

    @Transactional
    public Map<String, Object> login(String email, String password) {
        User user = this.getUser(email, password);
        Instant now = Instant.now();
        JwtClaimsSet.Builder claims = JwtClaimsSet.builder().issuer("hrms-identity").issuedAt(now).expiresAt(now.plusSeconds(900))
                .subject(user.getId().toString()).claim("email", user.getEmail());
        if (user.getTenant() != null) claims.claim("tenant_id", user.getTenant().getId().toString());
        String token = jwtEncoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims.build())).getTokenValue();
        user.setLastLoginAt(now);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("access_token", token); result.put("token_type", "Bearer"); result.put("expires_in", 900);
        result.put("user_id", user.getId());
        // put employee_id
        // put permissions and roles
        result.put("tenant_id", user.getTenant() == null ? null : user.getTenant().getId());
        return result;
    }

    public User getUser(String email,  String password) {
        User user = users.findByEmailIgnoreCase(email == null ? "" : email.trim())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));
        if (user.getPassword() == null || !passwords.matches(password == null ? "" : password, user.getPassword()))
            throw new BadCredentialsException("Invalid email or password");
        if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) throw new BadCredentialsException("Invalid email or password");
        return user;
    }

}
