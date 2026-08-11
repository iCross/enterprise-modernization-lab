package com.example.modernization.policy.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PolicyRepository extends JpaRepository<PolicyEntity, String> {
  boolean existsByQuoteId(String quoteId);
}
