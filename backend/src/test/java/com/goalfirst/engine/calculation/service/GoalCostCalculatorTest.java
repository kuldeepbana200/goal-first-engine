package com.goalfirst.engine.calculation.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GoalCostCalculatorTest {

    private final GoalCostCalculator calculator = new GoalCostCalculator();

    @Test
    void handlesZeroMonthsAndZeroInflation() {
        assertEquals(0, calculator.calculateFutureGoalCost(
                new BigDecimal("1000"), new BigDecimal("0.05"), 0).compareTo(new BigDecimal("1000")));
        assertEquals(0, calculator.calculateFutureGoalCost(
                new BigDecimal("1000"), BigDecimal.ZERO, 24).compareTo(new BigDecimal("1000")));
    }

    @Test
    void compoundsPositiveInflationForFractionalYears() {
        BigDecimal futureCost = calculator.calculateFutureGoalCost(
                new BigDecimal("120000"), new BigDecimal("0.05"), 24);
        assertEquals(0, futureCost.compareTo(new BigDecimal("132300")));
    }

    @Test
    void supportsValidNegativeInflation() {
        BigDecimal futureCost = calculator.calculateFutureGoalCost(
                new BigDecimal("1000"), new BigDecimal("-0.10"), 12);
        assertEquals(0, futureCost.compareTo(new BigDecimal("900.0")));
    }
}
