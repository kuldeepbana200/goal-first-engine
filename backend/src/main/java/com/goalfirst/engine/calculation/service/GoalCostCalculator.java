package com.goalfirst.engine.calculation.service;

import java.math.BigDecimal;
import java.util.Objects;

public class GoalCostCalculator {

    public BigDecimal calculateFutureGoalCost(
            BigDecimal currentGoalCost,
            BigDecimal annualInflation,
            int monthsToGoal) {
        Objects.requireNonNull(currentGoalCost, "Current goal cost cannot be null.");
        if (currentGoalCost.signum() < 0) {
            throw new IllegalArgumentException("Current goal cost cannot be negative.");
        }
        return currentGoalCost.multiply(FractionalYearGrowthFactor.forMonths(annualInflation, monthsToGoal));
    }
}
