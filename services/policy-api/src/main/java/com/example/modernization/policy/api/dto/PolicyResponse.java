package com.example.modernization.policy.api.dto;

import java.time.Instant;
import java.time.LocalDate;

public record PolicyResponse(
    String id,
    String quoteId,
    String policyNumber,
    LocalDate effectiveDate,
    String status,
    Instant createdAt) {}
