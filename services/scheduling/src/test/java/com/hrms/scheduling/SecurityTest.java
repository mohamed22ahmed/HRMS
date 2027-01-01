package com.hrms.scheduling;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.test.web.servlet.ResultActions;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SecurityTest extends ApiTest {
    private static final Duration FIFTEEN_MINUTES = Duration.ofMinutes(15);

    @Test
    void withoutATokenYouDoNotGetIn() throws Exception {
        refused(mockMvc.perform(get("/api/v1/special-working-days")));
    }

    @Test
    void aTokenWithAnotherSecretIsRefused() throws Exception {
        JwtClaimsSet claims = StubToken.login(company, FIFTEEN_MINUTES).build();

        refused(withToken(StubToken.sign("somebody-else-wrote-this-secret-himself", claims)));
    }

    @Test
    void anOldTokenIsRefused() throws Exception {
        JwtClaimsSet claims = StubToken.login(company, FIFTEEN_MINUTES)
                .issuedAt(Instant.now().minus(Duration.ofHours(2)))
                .expiresAt(Instant.now().minus(Duration.ofHours(1)))
                .build();

        refused(withToken(StubToken.sign(StubToken.SECRET, claims)));
    }

    @Test
    void aTokenWithoutACompanyIsRefused() throws Exception {
        JwtClaimsSet claims = StubToken.login(company, FIFTEEN_MINUTES)
                .claims(all -> all.remove("tenant_id"))
                .build();

        refused(withToken(StubToken.sign(StubToken.SECRET, claims)));
    }

    // The login doesn't send permissions yet. So its token gets in, but it can't do anything here.
    @Test
    void theTokenFromTheLoginGetsInButHasNoPermissions() throws Exception {
        JwtClaimsSet claims = StubToken.login(company, FIFTEEN_MINUTES).build();

        withToken(StubToken.sign(StubToken.SECRET, claims))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.message").value("You are not allowed to do this"));
    }

    @Test
    void theStubTokenHasThem() throws Exception {
        mockMvc.perform(get("/api/v1/special-working-days").with(hr(company))).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/special-working-days").with(employee(company, UUID.randomUUID())))
                .andExpect(status().isForbidden());
    }

    private ResultActions withToken(String token) throws Exception {
        return mockMvc.perform(get("/api/v1/special-working-days").with(token(token)));
    }

    private static void refused(ResultActions answer) throws Exception {
        answer.andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("Please log in. The token is missing, wrong or expired."));
    }
}
