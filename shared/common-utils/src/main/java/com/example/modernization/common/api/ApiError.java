package com.example.modernization.common.api;

import java.time.Instant;
import java.util.List;

public record ApiError(
    Instant timestamp,
    int status,
    String code,
    String message,
    String path,
    String correlationId,
    List<ApiViolation> violations) {

  public ApiError {
    violations = violations == null ? List.of() : List.copyOf(violations);
  }
}
