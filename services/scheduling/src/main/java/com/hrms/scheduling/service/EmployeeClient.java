package com.hrms.scheduling.service;

import com.hrms.scheduling.config.CorrelationIdFilter;
import com.hrms.scheduling.dto.employee.BranchDto;
import com.hrms.scheduling.dto.employee.DepartmentDto;
import com.hrms.scheduling.dto.employee.EmployeeDto;
import com.hrms.scheduling.exception.EmployeeServiceException;
import com.hrms.scheduling.exception.ResourceNotFoundException;
import com.hrms.scheduling.security.CurrentUser;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

// The only class that talks to the employee service.
// It throws 404 when the employee doesn't exist in our company, and 503 when the employee service doesn't answer.
@Service
public class EmployeeClient {
    private final RestClient employeeService;
    private final JsonMapper json;

    public EmployeeClient(@Value("${employee-service.url}") String url, JsonMapper json) {
        // Without these two limits, our service would hang together with the employee service.
        JdkClientHttpRequestFactory requests = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build());
        requests.setReadTimeout(Duration.ofSeconds(3));
        this.employeeService = RestClient.builder().baseUrl(url + "/api/v1").requestFactory(requests).build();
        this.json = json;
    }

    public EmployeeDto getEmployee(UUID id) {
        return get("Employee", "/employees/{id}", id, EmployeeDto.class, EmployeeDto::tenantId);
    }

    public DepartmentDto getDepartment(UUID id) {
        return get("Department", "/departments/{id}", id, DepartmentDto.class, DepartmentDto::tenantId);
    }

    public BranchDto getBranch(UUID id) {
        return get("Branch", "/branches/{id}", id, BranchDto.class, BranchDto::tenantId);
    }

    private <T> T get(String name, String path, UUID id, Class<T> type, Function<T, UUID> tenantOf) {
        T found;
        try {
            JsonNode answer = employeeService.get()
                    .uri(path, id)
                    .headers(EmployeeClient::passOn)
                    .retrieve()
                    .requiredBody(JsonNode.class);
            found = json.treeToValue(answer.required("data"), type);
        } catch (HttpClientErrorException.NotFound exception) {
            throw new ResourceNotFoundException(name + " not found");
        } catch (RestClientException | JacksonException | IllegalStateException exception) {
            throw new EmployeeServiceException("Employee service is not available. Try again later.", exception);
        }

        // The employee of another company doesn't exist for us.
        if (!CurrentUser.tenantId().equals(Optional.ofNullable(tenantOf.apply(found)))) {
            throw new ResourceNotFoundException(name + " not found");
        }
        return found;
    }

    // The token of the user, and the id of the request.
    private static void passOn(HttpHeaders headers) {
        CurrentUser.token().ifPresent(jwt -> headers.setBearerAuth(jwt.getTokenValue()));
        Optional.ofNullable(MDC.get(CorrelationIdFilter.IN_THE_LOG))
                .ifPresent(id -> headers.set(CorrelationIdFilter.HEADER, id));
    }
}
