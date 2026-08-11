package com.example.modernization.policy.api.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record QuoteResponse(
    String id,
    String productCode,
    int applicantAge,
    BigDecimal coverageAmount,
    BigDecimal annualPremium,
    Instant createdAt) {}
