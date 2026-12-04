package com.apibridge.api.exception;

import com.apibridge.api.dto.CompatibilityErrorResponse;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(CompatibilityException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    public CompatibilityErrorResponse compatibility(CompatibilityException e) {
        return new CompatibilityErrorResponse(e.getCode(), e.getMessage(), "/api/bridge/v1/users", "/api/v2/users", e.getDetails());
    }
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> badRequest(IllegalArgumentException e) { return Map.of("error", e.getMessage()); }
}