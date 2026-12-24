package com.findback.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

// One JSON error shape for every failure.
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(NotFoundException.class)
    ResponseEntity<ErrorResponse> notFound(NotFoundException e) {
        return build(HttpStatus.NOT_FOUND, e.getMessage(), null);
    }

    @ExceptionHandler(ConflictException.class)
    ResponseEntity<ErrorResponse> conflict(ConflictException e) {
        return build(HttpStatus.CONFLICT, e.getMessage(), null);
    }

    @ExceptionHandler(UnauthorizedException.class)
    ResponseEntity<ErrorResponse> unauthorized(UnauthorizedException e) {
        return build(HttpStatus.UNAUTHORIZED, e.getMessage(), null);
    }

    @ExceptionHandler(ForbiddenException.class)
    ResponseEntity<ErrorResponse> forbidden(ForbiddenException e) {
        return build(HttpStatus.FORBIDDEN, e.getMessage(), null);
    }

    @ExceptionHandler(BadRequestException.class)
    ResponseEntity<ErrorResponse> badRequest(BadRequestException e) {
        return build(HttpStatus.BAD_REQUEST, e.getMessage(), null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErrorResponse> invalidBody(MethodArgumentNotValidException e) {

        Map<String, String> fields = new LinkedHashMap<>();

        e.getBindingResult().getFieldErrors().forEach(f ->
                fields.putIfAbsent(f.getField(), f.getDefaultMessage()));

        return build(HttpStatus.BAD_REQUEST, "Validation failed.", fields);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ErrorResponse> unreadable(HttpMessageNotReadableException e) {
        return build(HttpStatus.BAD_REQUEST,
                "Malformed request body (check JSON, dates as YYYY-MM-DD "
                        + "and enum values).", null);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    ResponseEntity<ErrorResponse> badParameter(
            MethodArgumentTypeMismatchException e) {
        return build(HttpStatus.BAD_REQUEST,
                "Invalid value for parameter '" + e.getName() + "'.", null);
    }

    // Two requests raced: the database index or @Version stopped the second.
    @ExceptionHandler({ObjectOptimisticLockingFailureException.class,
            DataIntegrityViolationException.class})
    ResponseEntity<ErrorResponse> raced(Exception e) {
        log.warn("Concurrent update rejected: {}", e.getMessage());
        return build(HttpStatus.CONFLICT,
                "The item or claim was changed by another request. "
                        + "Reload and try again.", null);
    }

    // Spring's own web errors (404 unknown URL, 405, 415, missing parameter...)
    // implement org.springframework.web.ErrorResponse and carry their own
    // status: keep it, only the JSON shape is ours.
    @ExceptionHandler(Exception.class)
    ResponseEntity<ErrorResponse> unexpected(Exception e) {

        if (e instanceof org.springframework.web.ErrorResponse web) {
            HttpStatus status = HttpStatus.valueOf(web.getStatusCode().value());
            return build(status, web.getBody().getDetail(), null);
        }

        log.error("Unexpected error", e);
        return build(HttpStatus.INTERNAL_SERVER_ERROR,
                "Unexpected server error.", null);
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status,
            String message, Map<String, String> fields) {

        return ResponseEntity.status(status).body(new ErrorResponse(
                Instant.now(), status.value(), status.getReasonPhrase(),
                message, fields));
    }
}
