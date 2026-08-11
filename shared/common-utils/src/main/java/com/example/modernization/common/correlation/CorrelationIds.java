package com.example.modernization.common.correlation;

import java.util.UUID;
import java.util.regex.Pattern;

public final class CorrelationIds {
  public static final String HEADER = "X-Correlation-ID";
  private static final Pattern SAFE_VALUE = Pattern.compile("[A-Za-z0-9][A-Za-z0-9._:-]{0,63}");

  private CorrelationIds() {}

  public static String normalizeOrGenerate(String candidate) {
    return candidate != null && SAFE_VALUE.matcher(candidate).matches()
        ? candidate
        : UUID.randomUUID().toString();
  }
}
