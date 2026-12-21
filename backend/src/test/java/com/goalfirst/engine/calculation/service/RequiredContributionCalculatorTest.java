package com.goalfirst.engine.calculation.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RequiredContributionCalculatorTest {

    private final RequiredContributionCalculator calculator = new RequiredContributionCalculator();

    @Test
    void returnsZeroWhenExistingSavingsCoverTheTargetEvenWithNoMonths() {
        assertEquals(BigDecimal.ZERO, calculator.calculateRequiredMonthlyContribution(
                new BigDecimal("1000"), new BigDecimal("1000"), new BigDecimal("0.05"), 12));
        assertEquals(BigDecimal.ZERO, calculator.calculateRequiredMonthlyContribution(
                new BigDecimal("1000"), new BigDecimal("1200"), BigDecimal.ZERO, 0));
    }

    @Test
    void calculatesZeroReturnAndZeroSavingsCases() {
        assertEquals(0, calculator.calculateRequiredMonthlyContribution(
                new BigDecimal("1200"), BigDecimal.ZERO, BigDecimal.ZERO, 12)
                .compareTo(new BigDecimal("100")));
        assertEquals(0, calculator.calculateRequiredMonthlyContribution(
                new BigDecimal("1500"), new BigDecimal("300"), BigDecimal.ZERO, 12)
                .compareTo(new BigDecimal("100")));
    }

    @Test
    void calculatesPositiveAndNegativeReturnCases() {
        BigDecimal positiveReturn = calculator.calculateRequiredMonthlyContribution(
                new BigDecimal("132300"), new BigDecimal("42436"), new BigDecimal("0.03"), 24);
        BigDecimal negativeReturn = calculator.calculateRequiredMonthlyContribution(
                new BigDecimal("900"), BigDecimal.ZERO, new BigDecimal("-0.10"), 12);

        assertEquals(0, positiveReturn.setScale(2, java.math.RoundingMode.HALF_UP)
                .compareTo(new BigDecimal("3639.23")));
        assertTrue(negativeReturn.compareTo(new BigDecimal("75")) > 0);
        assertTrue(negativeReturn.compareTo(new BigDecimal("100")) < 0);
    }

    @Test
    void rejectsImpossibleZeroMonthAndInvalidReturn() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateRequiredMonthlyContribution(
                        new BigDecimal("1000"), new BigDecimal("500"), BigDecimal.ZERO, 0));
        assertEquals(
                "Cannot calculate required monthly contribution when zero months remain "
                        + "and existing savings do not cover the goal.",
                exception.getMessage());
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateRequiredMonthlyContribution(
                        new BigDecimal("1000"), BigDecimal.ZERO, BigDecimal.ONE.negate(), 12));
    }
}
