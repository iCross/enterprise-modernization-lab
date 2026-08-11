package com.example.modernization.policy.api.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record CreateQuoteRequest(
    @NotBlank String productCode,
    @Min(18) @Max(80) int applicantAge,
    @NotNull @DecimalMin("10000.00") @DecimalMax("1000000.00") BigDecimal coverageAmount) {}
