package com.example.modernization.policy.service;

import java.math.BigDecimal;

public interface PremiumCalculator {
  BigDecimal calculate(String productCode, int applicantAge, BigDecimal coverageAmount);
}
