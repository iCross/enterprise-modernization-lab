package com.example.modernization.policy.api;

import com.example.modernization.common.api.ApiError;
import com.example.modernization.common.api.ApiViolation;
import com.example.modernization.common.correlation.RequestContext;
import com.example.modernization.policy.service.ResourceConflictException;
import com.example.modernization.policy.service.ResourceNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(ResourceNotFoundException.class)
  ResponseEntity<ApiError> notFound(ResourceNotFoundException exception, HttpServletRequest request) {
    return error(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", exception.getMessage(), request, List.of());
  }

  @ExceptionHandler(ResourceConflictException.class)
  ResponseEntity<ApiError> conflict(ResourceConflictException exception, HttpServletRequest request) {
    return error(HttpStatus.CONFLICT, "RESOURCE_CONFLICT", exception.getMessage(), request, List.of());
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  ResponseEntity<ApiError> validation(
      MethodArgumentNotValidException exception, HttpServletRequest request) {
    var violations =
        exception.getBindingResult().getFieldErrors().stream()
            .map(field -> new ApiViolation(field.getField(), field.getDefaultMessage()))
            .sorted((left, right) -> left.field().compareTo(right.field()))
            .toList();
    return error(
        HttpStatus.BAD_REQUEST,
        "VALIDATION_FAILED",
        "Request validation failed",
        request,
        violations);
  }

  @ExceptionHandler({HttpMessageNotReadableException.class, IllegalArgumentException.class})
  ResponseEntity<ApiError> invalidRequest(Exception exception, HttpServletRequest request) {
    return error(
        HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "The request could not be processed", request, List.of());
  }

  private ResponseEntity<ApiError> error(
      HttpStatus status,
      String code,
      String message,
      HttpServletRequest request,
      List<ApiViolation> violations) {
    return ResponseEntity.status(status)
        .body(
            new ApiError(
                Instant.now(),
                status.value(),
                code,
                message,
                request.getRequestURI(),
                RequestContext.correlationId().orElse("unavailable"),
                violations));
  }
}
