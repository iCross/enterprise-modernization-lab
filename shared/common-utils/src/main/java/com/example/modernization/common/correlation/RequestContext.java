package com.example.modernization.common.correlation;

import java.util.Optional;

public final class RequestContext {
  private static final ThreadLocal<String> CORRELATION_ID = new ThreadLocal<>();

  private RequestContext() {}

  public static Optional<String> correlationId() {
    return Optional.ofNullable(CORRELATION_ID.get());
  }

  static void setCorrelationId(String correlationId) {
    CORRELATION_ID.set(correlationId);
  }

  static void clear() {
    CORRELATION_ID.remove();
  }
}
