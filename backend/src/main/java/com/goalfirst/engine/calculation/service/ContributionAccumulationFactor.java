package com.goalfirst.engine.calculation.service;

import java.math.BigDecimal;

final class ContributionAccumulationFactor {

    private ContributionAccumulationFactor() {
    }

    static BigDecimal forMonths(BigDecimal annualReturn, int monthsToGoal) {
        FractionalYearGrowthFactor.validateAnnualRate(annualReturn);
        if (monthsToGoal < 0) {
            throw new IllegalArgumentException("Months to goal cannot be negative.");
        }

        BigDecimal accumulationFactor = BigDecimal.ZERO;
        for (int remainingMonths = monthsToGoal - 1; remainingMonths >= 0; remainingMonths--) {
            accumulationFactor = accumulationFactor.add(
                    FractionalYearGrowthFactor.forMonths(annualReturn, remainingMonths));
        }
        return accumulationFactor;
    }
}
