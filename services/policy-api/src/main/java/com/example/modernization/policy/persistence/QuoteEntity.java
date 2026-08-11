package com.example.modernization.policy.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "quotes")
public class QuoteEntity {
  @Id
  @Column(length = 36)
  private String id;

  @Column(name = "product_code", nullable = false, length = 32)
  private String productCode;

  @Column(name = "applicant_age", nullable = false)
  private int applicantAge;

  @Column(name = "coverage_amount", nullable = false, precision = 19, scale = 2)
  private BigDecimal coverageAmount;

  @Column(name = "annual_premium", nullable = false, precision = 19, scale = 2)
  private BigDecimal annualPremium;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  protected QuoteEntity() {}

  public QuoteEntity(
      String id,
      String productCode,
      int applicantAge,
      BigDecimal coverageAmount,
      BigDecimal annualPremium,
      Instant createdAt) {
    this.id = id;
    this.productCode = productCode;
    this.applicantAge = applicantAge;
    this.coverageAmount = coverageAmount;
    this.annualPremium = annualPremium;
    this.createdAt = createdAt;
  }

  public String getId() { return id; }
  public String getProductCode() { return productCode; }
  public int getApplicantAge() { return applicantAge; }
  public BigDecimal getCoverageAmount() { return coverageAmount; }
  public BigDecimal getAnnualPremium() { return annualPremium; }
  public Instant getCreatedAt() { return createdAt; }
}
