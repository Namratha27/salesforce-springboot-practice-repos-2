package com.example.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.*;

// ── Custom exceptions ──────────────────────────────────────────────────────────

class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String resource, String field, Object value) {
        super(String.format("%s not found with %s: '%s'", resource, field, value));
    }
}

class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String resource, String field, Object value) {
        super(String.format("%s already exists with %s: '%s'", resource, field, value));
    }
}

// ── Global handler ─────────────────────────────────────────────────────────────

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 404 – resource not found.
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(ResourceNotFoundException ex, WebRequest req) {
        log.error("404 ResourceNotFound: {}", ex.getMessage());
        ApiError error = new ApiError(
                HttpStatus.NOT_FOUND.value(),
                "Not Found",
                ex.getMessage(),
                null,
                req.getDescription(false)
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    /**
     * 409 – duplicate resource.
     */
    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ApiError> handleDuplicate(DuplicateResourceException ex, WebRequest req) {
        log.warn("409 Conflict: {}", ex.getMessage());
        ApiError error = new ApiError(
                HttpStatus.CONFLICT.value(),
                "Conflict",
                ex.getMessage(),
                null,
                req.getDescription(false)
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    /**
     * 400 – @Valid annotation failure with per-field messages.
     * This is the key pattern Salesforce HackerRank tests.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex, WebRequest req) {
        log.warn("400 Validation failure: {} error(s)", ex.getBindingResult().getErrorCount());

        Map<String, String> fieldErrors = new LinkedHashMap<>();
        ex.getBindingResult().getAllErrors().forEach(err -> {
            String field = ((FieldError) err).getField();
            String msg = err.getDefaultMessage();
            fieldErrors.put(field, msg);
        });

        ApiError error = new ApiError(
                HttpStatus.BAD_REQUEST.value(),
                "Validation Failed",
                "One or more fields failed validation",
                fieldErrors,
                req.getDescription(false)
        );
        return ResponseEntity.badRequest().body(error);
    }

    /**
     * 400 – Malformed JSON body.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleMalformedJson(HttpMessageNotReadableException ex, WebRequest req) {
        log.warn("400 Malformed JSON: {}", ex.getMessage());
        return ResponseEntity.badRequest().body(new ApiError(
                400, "Bad Request", "Malformed JSON request body", null, req.getDescription(false)
        ));
    }

    /**
     * 400 – Wrong type for a path/query variable.
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> handleTypeMismatch(MethodArgumentTypeMismatchException ex, WebRequest req) {
        String msg = String.format("Parameter '%s' must be of type %s",
                ex.getName(), ex.getRequiredType() != null ? ex.getRequiredType().getSimpleName() : "unknown");
        log.warn("400 TypeMismatch: {}", msg);
        return ResponseEntity.badRequest().body(
                new ApiError(400, "Bad Request", msg, null, req.getDescription(false)));
    }

    /**
     * 400 – Missing required request parameter.
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiError> handleMissingParam(MissingServletRequestParameterException ex, WebRequest req) {
        String msg = String.format("Required parameter '%s' is missing", ex.getParameterName());
        log.warn("400 MissingParam: {}", msg);
        return ResponseEntity.badRequest().body(
                new ApiError(400, "Bad Request", msg, null, req.getDescription(false)));
    }

    /**
     * 500 – catch-all.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleAll(Exception ex, WebRequest req) {
        log.error("500 Unexpected error: {}", ex.getMessage(), ex);
        return ResponseEntity.internalServerError().body(new ApiError(
                500, "Internal Server Error", "An unexpected error occurred",
                null, req.getDescription(false)
        ));
    }

    // ── Response body ──────────────────────────────────────────────────────────
    public record ApiError(
            int status,
            String error,
            String message,
            Map<String, String> fieldErrors,  // null unless validation error
            String path
    ) {
        // Constructor injects timestamp automatically
        public String timestamp() { return LocalDateTime.now().toString(); }
    }
}
