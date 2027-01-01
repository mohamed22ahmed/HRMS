package com.hrms.scheduling;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.util.List;
import java.util.UUID;

// Extend this class to test an endpoint: mockMvc.perform(get("/api/v1/...").with(hr(company)))
// The tests have their own tables in the schema "tests", so they never touch the data you work with.
@SpringBootTest(properties = {"spring.flyway.default-schema=tests", "spring.datasource.hikari.schema=tests"})
@ActiveProfiles("local")
@AutoConfigureMockMvc
public abstract class ApiTest {
    // Every test gets two new companies, so it never sees the data of another test.
    protected final UUID company = UUID.randomUUID();
    protected final UUID otherCompany = UUID.randomUUID();

    @Autowired
    protected MockMvc mockMvc;

    // Somebody from HR with all nine permissions.
    protected static RequestPostProcessor hr(UUID company) {
        return token(StubToken.create(company, UUID.randomUUID(), "HR_MANAGER", StubToken.ALL_PERMISSIONS));
    }

    // An employee, with only the permissions you name.
    protected static RequestPostProcessor employee(UUID company, UUID employeeId, String... permissions) {
        return token(StubToken.create(company, employeeId, "EMPLOYEE", List.of(permissions)));
    }

    protected static RequestPostProcessor token(String token) {
        return request -> {
            request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token);
            return request;
        };
    }
}
