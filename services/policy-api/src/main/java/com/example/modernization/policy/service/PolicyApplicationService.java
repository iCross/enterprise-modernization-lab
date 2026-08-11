package com.example.modernization.policy.service;

import com.example.modernization.policy.api.dto.CreatePolicyRequest;
import com.example.modernization.policy.api.dto.CreateQuoteRequest;
import com.example.modernization.policy.api.dto.PolicyResponse;
import com.example.modernization.policy.api.dto.ProductResponse;
import com.example.modernization.policy.api.dto.QuoteResponse;
import com.example.modernization.policy.persistence.PolicyEntity;
import com.example.modernization.policy.persistence.PolicyRepository;
import com.example.modernization.policy.persistence.ProductRepository;
import com.example.modernization.policy.persistence.QuoteEntity;
import com.example.modernization.policy.persistence.QuoteRepository;
import java.time.Clock;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PolicyApplicationService {
  private final ProductRepository products;
  private final QuoteRepository quotes;
  private final PolicyRepository policies;
  private final PremiumCalculator premiumCalculator;
  private final Clock clock;

  public PolicyApplicationService(
      ProductRepository products,
      QuoteRepository quotes,
      PolicyRepository policies,
      PremiumCalculator premiumCalculator,
      Clock clock) {
    this.products = products;
    this.quotes = quotes;
    this.policies = policies;
    this.premiumCalculator = premiumCalculator;
    this.clock = clock;
  }

  @Transactional(readOnly = true)
  public List<ProductResponse> listProducts() {
    return products.findAllByActiveTrueOrderByCode().stream()
        .map(product -> new ProductResponse(product.getCode(), product.getName()))
        .toList();
  }

  @Transactional
  public QuoteResponse createQuote(CreateQuoteRequest request) {
    var product =
        products
            .findById(request.productCode())
            .filter(candidate -> candidate.isActive())
            .orElseThrow(() -> new ResourceNotFoundException("Active product was not found"));
    var premium =
        premiumCalculator.calculate(
            product.getCode(), request.applicantAge(), request.coverageAmount());
    var quote =
        quotes.save(
            new QuoteEntity(
                UUID.randomUUID().toString(),
                product.getCode(),
                request.applicantAge(),
                request.coverageAmount(),
                premium,
                clock.instant()));
    return toResponse(quote);
  }

  @Transactional
  public PolicyResponse createPolicy(CreatePolicyRequest request) {
    quotes
        .findById(request.quoteId())
        .orElseThrow(() -> new ResourceNotFoundException("Quote was not found"));
    if (policies.existsByQuoteId(request.quoteId())) {
      throw new ResourceConflictException("A policy has already been issued for this quote");
    }

    String id = UUID.randomUUID().toString();
    var policy =
        new PolicyEntity(
            id,
            request.quoteId(),
            "POL-" + id.substring(0, 8).toUpperCase(Locale.ROOT),
            request.effectiveDate(),
            "ACTIVE",
            clock.instant());
    try {
      return toResponse(policies.saveAndFlush(policy));
    } catch (DataIntegrityViolationException exception) {
      throw new ResourceConflictException("A policy has already been issued for this quote");
    }
  }

  @Transactional(readOnly = true)
  public PolicyResponse getPolicy(String id) {
    return policies
        .findById(id)
        .map(PolicyApplicationService::toResponse)
        .orElseThrow(() -> new ResourceNotFoundException("Policy was not found"));
  }

  private static QuoteResponse toResponse(QuoteEntity quote) {
    return new QuoteResponse(
        quote.getId(),
        quote.getProductCode(),
        quote.getApplicantAge(),
        quote.getCoverageAmount(),
        quote.getAnnualPremium(),
        quote.getCreatedAt());
  }

  private static PolicyResponse toResponse(PolicyEntity policy) {
    return new PolicyResponse(
        policy.getId(),
        policy.getQuoteId(),
        policy.getPolicyNumber(),
        policy.getEffectiveDate(),
        policy.getStatus(),
        policy.getCreatedAt());
  }
}
