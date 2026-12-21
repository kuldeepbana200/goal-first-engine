package com.goalfirst.engine.calculation.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ContributionProjectionCalculatorTest {

    private final ContributionProjectionCalculator calculator = new ContributionProjectionCalculator();

    @Test
    void handlesNoContributionAndZeroMonths() {
        assertEquals(BigDecimal.ZERO, calculator.calculateFutureValue(
                BigDecimal.ZERO, new BigDecimal("0.03"), 24));
        assertEquals(BigDecimal.ZERO, calculator.calculateFutureValue(
                new BigDecimal("100"), new BigDecimal("0.03"), 0));
    }

    @Test
    void validatesReturnEvenWhenNoMonthsRemainOrContributionIsZero() {
        assertThrows(NullPointerException.class, () -> calculator.calculateFutureValue(
                new BigDecimal("100"), null, 0));
        assertThrows(IllegalArgumentException.class, () -> calculator.calculateFutureValue(
                new BigDecimal("100"), BigDecimal.ONE.negate(), 0));
        assertThrows(NullPointerException.class, () -> calculator.calculateFutureValue(
                BigDecimal.ZERO, null, 12));
    }

    @Test
    void oneMonthContributionEarnsNoGrowth() {
        assertEquals(0, calculator.calculateFutureValue(
                new BigDecimal("100"), new BigDecimal("0.50"), 1).compareTo(new BigDecimal("100")));
    }

    @Test
    void zeroReturnAddsAllMonthEndContributionsWithoutGrowth() {
        assertEquals(0, calculator.calculateFutureValue(
                new BigDecimal("100"), BigDecimal.ZERO, 12).compareTo(new BigDecimal("1200")));
    }

    @Test
    void appliesMonthEndTimingForTwelveAndTwentyFourMonths() {
        BigDecimal twelveMonths = calculator.calculateFutureValue(
                new BigDecimal("100"), new BigDecimal("0.12"), 12);
        BigDecimal twentyFourMonths = calculator.calculateFutureValue(
                new BigDecimal("3000"), new BigDecimal("0.03"), 24);

        assertEquals(0, twelveMonths.compareTo(new BigDecimal("100").multiply(
                sumGrowthFactors(new BigDecimal("0.12"), 12))));
        assertEquals(0, twentyFourMonths.setScale(2, java.math.RoundingMode.HALF_UP)
                .compareTo(new BigDecimal("74079.49")));
        assertEquals(0, calculator.calculateFutureValue(
                new BigDecimal("3000"), new BigDecimal("0.03"), 1).compareTo(new BigDecimal("3000")));
    }

    private BigDecimal sumGrowthFactors(BigDecimal annualReturn, int months) {
        BigDecimal sum = BigDecimal.ZERO;
        for (int remainingMonths = months - 1; remainingMonths >= 0; remainingMonths--) {
            sum = sum.add(FractionalYearGrowthFactor.forMonths(annualReturn, remainingMonths));
        }
        return sum;
    }
}
