package com.example.modernization.policy.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "policies")
public class PolicyEntity {
  @Id
  @Column(length = 36)
  private String id;

  @Column(name = "quote_id", nullable = false, unique = true, length = 36)
  private String quoteId;

  @Column(name = "policy_number", nullable = false, unique = true, length = 32)
  private String policyNumber;

  @Column(name = "effective_date", nullable = false)
  private LocalDate effectiveDate;

  @Column(nullable = false, length = 24)
  private String status;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  protected PolicyEntity() {}

  public PolicyEntity(
      String id,
      String quoteId,
      String policyNumber,
      LocalDate effectiveDate,
      String status,
      Instant createdAt) {
    this.id = id;
    this.quoteId = quoteId;
    this.policyNumber = policyNumber;
    this.effectiveDate = effectiveDate;
    this.status = status;
    this.createdAt = createdAt;
  }

  public String getId() { return id; }
  public String getQuoteId() { return quoteId; }
  public String getPolicyNumber() { return policyNumber; }
  public LocalDate getEffectiveDate() { return effectiveDate; }
  public String getStatus() { return status; }
  public Instant getCreatedAt() { return createdAt; }
}
