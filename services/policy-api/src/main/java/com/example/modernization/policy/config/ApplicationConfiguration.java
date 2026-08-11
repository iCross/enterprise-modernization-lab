package com.example.modernization.policy.config;

import com.example.modernization.common.correlation.CorrelationIdFilter;
import com.example.modernization.legacy.LegacyPremiumCalculator;
import com.example.modernization.policy.service.LegacyPremiumCalculatorAdapter;
import com.example.modernization.policy.service.PremiumCalculator;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationConfiguration {

  @Bean
  CorrelationIdFilter correlationIdFilter() {
    return new CorrelationIdFilter();
  }

  @Bean
  Clock clock() {
    return Clock.systemUTC();
  }

  @Bean
  PremiumCalculator premiumCalculator() {
    return new LegacyPremiumCalculatorAdapter(new LegacyPremiumCalculator());
  }
}
