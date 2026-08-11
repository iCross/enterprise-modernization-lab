package com.example.modernization.legacy;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Characterized legacy premium rules. This class deliberately keeps its imperative shape until
 * the replacement rules engine is introduced behind the modern API boundary.
 */
public class LegacyPremiumCalculator {

  public BigDecimal calculate(String productCode, int applicantAge, BigDecimal coverageAmount) {
    if (productCode == null || coverageAmount == null) {
      throw new IllegalArgumentException("Product and coverage are required");
    }
    if (applicantAge < 18 || applicantAge > 80) {
      throw new IllegalArgumentException("Applicant age must be between 18 and 80");
    }
    if (coverageAmount.compareTo(new BigDecimal("10000")) < 0
        || coverageAmount.compareTo(new BigDecimal("1000000")) > 0) {
      throw new IllegalArgumentException("Coverage must be between 10000 and 1000000");
    }

    BigDecimal rate;
    if ("TERM_LIFE".equals(productCode)) {
      rate = new BigDecimal("0.80");
    } else if ("WHOLE_LIFE".equals(productCode)) {
      rate = new BigDecimal("1.40");
    } else {
      throw new IllegalArgumentException("Unknown product: " + productCode);
    }

    BigDecimal ageFactor;
    if (applicantAge < 30) {
      ageFactor = new BigDecimal("0.85");
    } else if (applicantAge < 50) {
      ageFactor = BigDecimal.ONE;
    } else {
      ageFactor = new BigDecimal("1.50");
    }

    return coverageAmount
        .divide(new BigDecimal("1000"), 8, RoundingMode.HALF_UP)
        .multiply(rate)
        .multiply(ageFactor)
        .setScale(2, RoundingMode.HALF_UP);
  }
}
