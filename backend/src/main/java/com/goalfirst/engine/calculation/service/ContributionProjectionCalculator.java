package com.goalfirst.engine.calculation.service;

import java.math.BigDecimal;
import java.util.Objects;

public class ContributionProjectionCalculator {

    public BigDecimal calculateFutureValue(
            BigDecimal monthlyContribution,
            BigDecimal annualReturn,
            int monthsToGoal) {
        Objects.requireNonNull(monthlyContribution, "Monthly contribution cannot be null.");
        if (monthlyContribution.signum() < 0) {
            throw new IllegalArgumentException("Monthly contribution cannot be negative.");
        }
        if (monthsToGoal < 0) {
            throw new IllegalArgumentException("Months to goal cannot be negative.");
        }
        FractionalYearGrowthFactor.validateAnnualRate(annualReturn);
        if (monthsToGoal == 0 || monthlyContribution.signum() == 0) {
            return BigDecimal.ZERO;
        }
        return monthlyContribution.multiply(
                ContributionAccumulationFactor.forMonths(annualReturn, monthsToGoal));
    }
}
