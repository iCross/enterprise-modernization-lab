package com.example.modernization.policy.api.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record CreatePolicyRequest(
    @NotBlank String quoteId, @NotNull @FutureOrPresent LocalDate effectiveDate) {}
