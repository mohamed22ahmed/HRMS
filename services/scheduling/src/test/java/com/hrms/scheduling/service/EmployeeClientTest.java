package com.hrms.scheduling.service;

import com.hrms.scheduling.dto.employee.EmployeeDto;
import com.hrms.scheduling.exception.EmployeeServiceException;
import com.hrms.scheduling.exception.ResourceNotFoundException;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// A small server plays the employee service, so nobody has to start the real one for this test.
class EmployeeClientTest {
    private final UUID company = UUID.randomUUID();
    private final UUID id = UUID.randomUUID();
    private final UUID other = UUID.randomUUID();
    private HttpServer employeeService;
    private EmployeeClient employeeClient;
    private String receivedToken;
    private String receivedId;

    @BeforeEach
    void startTheServer() throws IOException {
        employeeService = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        employeeService.start();
        employeeClient = new EmployeeClient(
                "http://localhost:" + employeeService.getAddress().getPort(), JsonMapper.builder().build());

        Jwt token = Jwt.withTokenValue("the-token").header("alg", "HS256")
                .subject(UUID.randomUUID().toString()).claim("tenant_id", company.toString()).build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(token, List.of()));
    }

    @AfterEach
    void stopTheServer() {
        employeeService.stop(0);
        SecurityContextHolder.clearContext();
        MDC.clear();
    }

    @Test
    void readsAnEmployee() {
        answer("/employees/", 200, """
                {"status": 200, "message": "Employee retrieved successfully", "data": {"id": "%s", "tenant_id": "%s",
                 "first_name": "Karim", "department_id": "%s", "employment_status": "ACTIVE"}}
                """.formatted(id, company, other));

        assertThat(employeeClient.getEmployee(id)).isEqualTo(new EmployeeDto(id, company, other, "ACTIVE"));
        assertThat(receivedToken).isEqualTo("Bearer the-token");
    }

    @Test
    void theIdOfTheRequestGoesWithIt() {
        answer("/employees/", 200, "{\"data\": {\"id\": \"%s\", \"tenant_id\": \"%s\"}}".formatted(id, company));
        MDC.put("correlationId", "from-the-gateway");

        employeeClient.getEmployee(id);

        assertThat(receivedId).isEqualTo("from-the-gateway");
    }

    @Test
    void readsTheBranchOfADepartment() {
        answer("/departments/", 200, "{\"data\": {\"id\": \"%s\", \"tenant_id\": \"%s\", \"branch_id\": \"%s\"}}"
                .formatted(id, company, other));
        answer("/branches/", 200, "{\"data\": {\"id\": \"%s\", \"tenant_id\": \"%s\"}}".formatted(other, company));

        UUID branchId = employeeClient.getDepartment(id).branchId();

        assertThat(employeeClient.getBranch(branchId).id()).isEqualTo(other);
    }

    @Test
    void anUnknownEmployeeIsNotFound() {
        answer("/employees/", 404, "{\"status\": 404, \"message\": \"Employee not found\"}");

        assertThatThrownBy(() -> employeeClient.getEmployee(id))
                .isInstanceOf(ResourceNotFoundException.class).hasMessage("Employee not found");
    }

    @Test
    void theEmployeeOfAnotherCompanyIsNotFoundEither() {
        answer("/employees/", 200, "{\"data\": {\"id\": \"%s\", \"tenant_id\": \"%s\"}}".formatted(id, other));

        assertThatThrownBy(() -> employeeClient.getEmployee(id))
                .isInstanceOf(ResourceNotFoundException.class).hasMessage("Employee not found");
    }

    @Test
    void anErrorOverThereBecomesOneClearException() {
        answer("/employees/", 500, "{\"status\": 500, \"message\": \"Something broke\"}");
        answer("/departments/", 200, "this is not JSON");
        answer("/branches/", 200, "{\"message\": \"There is no data in here\"}");

        assertThatThrownBy(() -> employeeClient.getEmployee(id)).isInstanceOf(EmployeeServiceException.class);
        assertThatThrownBy(() -> employeeClient.getDepartment(id)).isInstanceOf(EmployeeServiceException.class);
        assertThatThrownBy(() -> employeeClient.getBranch(id)).isInstanceOf(EmployeeServiceException.class);
    }

    @Test
    void nobodyAnswers() {
        employeeService.stop(0);

        assertThatThrownBy(() -> employeeClient.getEmployee(id))
                .isInstanceOf(EmployeeServiceException.class)
                .hasMessage("Employee service is not available. Try again later.");
    }

    private void answer(String path, int code, String json) {
        employeeService.createContext("/api/v1" + path, exchange -> {
            receivedToken = exchange.getRequestHeaders().getFirst("Authorization");
            receivedId = exchange.getRequestHeaders().getFirst("X-Correlation-Id");
            byte[] body = json.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(code, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
    }
}
