package com.goalfirst.engine.calculation.model;

import java.math.BigDecimal;

public record CalculationResult(
        BigDecimal futureGoalCost,
        BigDecimal futureValueExistingSavings,
        BigDecimal futureValueMonthlyContributions,
        BigDecimal projectedTotalFunds,
        BigDecimal fundingShortfall,
        BigDecimal requiredMonthlyContribution,
        BigDecimal currentGoalCost,
        BigDecimal annualInflation,
        BigDecimal annualReturn,
        int monthsToGoal,
        BigDecimal existingSavings,
        BigDecimal plannedMonthlyContribution) {
}
