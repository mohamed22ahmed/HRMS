package com.hrms.scheduling.exception;

import com.hrms.scheduling.dto.common.ApiResponseDto;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.LinkedHashMap;
import java.util.Map;

// Throw one of our exceptions anywhere, and this class turns it into the right answer.
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<Object> handleBadRequest(BadRequestException exception) {
        return failure(400, exception.getMessage());
    }

    // A list with ?sort=... and a field that doesn't exist.
    @ExceptionHandler(PropertyReferenceException.class)
    public ResponseEntity<Object> handleUnknownSort(PropertyReferenceException exception) {
        return failure(400, "You can't sort by " + exception.getPropertyName());
    }

    // No token, a wrong one, or an old one.
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Object> handleNotLoggedIn(AuthenticationException exception) {
        return ResponseEntity.status(401)
                .header(HttpHeaders.WWW_AUTHENTICATE, "Bearer")
                .body(ApiResponseDto.failure(401, "Please log in. The token is missing, wrong or expired.", null));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Object> handleNotAllowed(AccessDeniedException exception) {
        return failure(403, "You are not allowed to do this");
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Object> handleNotFound(ResourceNotFoundException exception) {
        return failure(404, exception.getMessage());
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<Object> handleConflict(ConflictException exception) {
        return failure(409, exception.getMessage());
    }

    // A rule in the database refused it, for example because two people saved the same thing at the same moment.
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Object> handleRefusedByDatabase(DataIntegrityViolationException exception) {
        logger.warn("The database refused the data", exception);
        return failure(409, "The data conflicts with an existing record");
    }

    @ExceptionHandler(EmployeeServiceException.class)
    public ResponseEntity<Object> handleEmployeeService(EmployeeServiceException exception) {
        logger.warn("No answer from the employee service", exception);
        return failure(503, exception.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleServerError(Exception exception) {
        logger.error("Unexpected error", exception);
        return failure(500, "An unexpected error occurred");
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors().forEach(error ->
                errors.putIfAbsent(error.getField(), error.getDefaultMessage()));
        return ResponseEntity.badRequest().body(ApiResponseDto.failure(400, "Validation errors", errors));
    }

    // Broken JSON, wrong id format, unknown URL: Spring finds the right code, and we only change the format.
    @Override
    protected ResponseEntity<Object> createResponseEntity(
            Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String message = body instanceof ProblemDetail problem ? problem.getDetail() : "Request failed";
        return new ResponseEntity<>(ApiResponseDto.failure(status.value(), message, null), headers, status);
    }

    private static ResponseEntity<Object> failure(int status, String message) {
        return ResponseEntity.status(status).body(ApiResponseDto.failure(status, message, null));
    }
}
