package com.goalfirst.engine.calculation.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ExistingSavingsCalculatorTest {

    private final ExistingSavingsCalculator calculator = new ExistingSavingsCalculator();

    @Test
    void handlesZeroSavingsMonthsAndReturn() {
        assertEquals(0, calculator.calculateFutureValue(
                BigDecimal.ZERO, new BigDecimal("0.03"), 24).compareTo(BigDecimal.ZERO));
        assertEquals(0, calculator.calculateFutureValue(
                new BigDecimal("40000"), new BigDecimal("0.03"), 0).compareTo(new BigDecimal("40000")));
        assertEquals(0, calculator.calculateFutureValue(
                new BigDecimal("40000"), BigDecimal.ZERO, 24).compareTo(new BigDecimal("40000")));
    }

    @Test
    void compoundsExistingSavingsUsingAnnualReturn() {
        BigDecimal futureValue = calculator.calculateFutureValue(
                new BigDecimal("40000"), new BigDecimal("0.03"), 24);
        assertEquals(0, futureValue.compareTo(new BigDecimal("42436")));
    }

    @Test
    void supportsValidNegativeReturn() {
        BigDecimal futureValue = calculator.calculateFutureValue(
                new BigDecimal("1000"), new BigDecimal("-0.10"), 12);
        assertEquals(0, futureValue.compareTo(new BigDecimal("900.0")));
    }
}
