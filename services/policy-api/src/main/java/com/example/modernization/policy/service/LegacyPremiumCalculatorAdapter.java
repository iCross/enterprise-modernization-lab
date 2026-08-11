package com.example.modernization.policy.service;

import com.example.modernization.legacy.LegacyPremiumCalculator;
import java.math.BigDecimal;

public final class LegacyPremiumCalculatorAdapter implements PremiumCalculator {
  private final LegacyPremiumCalculator legacyCalculator;

  public LegacyPremiumCalculatorAdapter(LegacyPremiumCalculator legacyCalculator) {
    this.legacyCalculator = legacyCalculator;
  }

  @Override
  public BigDecimal calculate(String productCode, int applicantAge, BigDecimal coverageAmount) {
    return legacyCalculator.calculate(productCode, applicantAge, coverageAmount);
  }
}
