package com.example.modernization.legacy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class LegacyPremiumCalculatorCharacterizationTest {

  private final LegacyPremiumCalculator calculator = new LegacyPremiumCalculator();

  @ParameterizedTest(name = "{0}, age {1}, coverage {2} => {3}")
  @MethodSource("knownPremiums")
  void preservesKnownPremiums(String product, int age, String coverage, String expected) {
    assertEquals(
        new BigDecimal(expected), calculator.calculate(product, age, new BigDecimal(coverage)));
  }

  static Stream<Arguments> knownPremiums() {
    return Stream.of(
        Arguments.of("TERM_LIFE", 29, "100000", "68.00"),
        Arguments.of("TERM_LIFE", 30, "100000", "80.00"),
        Arguments.of("TERM_LIFE", 49, "100000", "80.00"),
        Arguments.of("TERM_LIFE", 50, "100000", "120.00"),
        Arguments.of("WHOLE_LIFE", 29, "100000", "119.00"),
        Arguments.of("WHOLE_LIFE", 50, "100000", "210.00"),
        Arguments.of("TERM_LIFE", 18, "10000", "6.80"),
        Arguments.of("WHOLE_LIFE", 80, "1000000", "2100.00"));
  }

  @Test
  void rejectsUnknownProduct() {
    assertThrows(
        IllegalArgumentException.class,
        () -> calculator.calculate("UNKNOWN", 35, new BigDecimal("100000")));
  }

  @Test
  void rejectsOutOfRangeInputs() {
    assertThrows(
        IllegalArgumentException.class,
        () -> calculator.calculate("TERM_LIFE", 17, new BigDecimal("100000")));
    assertThrows(
        IllegalArgumentException.class,
        () -> calculator.calculate("TERM_LIFE", 35, new BigDecimal("9999")));
  }
}
