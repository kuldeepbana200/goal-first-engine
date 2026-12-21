package com.goalfirst.engine.calculation.service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.Objects;

public class RequiredContributionCalculator {

    private static final String ZERO_MONTHS_ERROR =
            "Cannot calculate required monthly contribution when zero months remain "
                    + "and existing savings do not cover the goal.";

    public BigDecimal calculateRequiredMonthlyContribution(
            BigDecimal futureGoalCost,
            BigDecimal futureValueExistingSavings,
            BigDecimal annualReturn,
            int monthsToGoal) {
        Objects.requireNonNull(futureGoalCost, "Future goal cost cannot be null.");
        Objects.requireNonNull(futureValueExistingSavings, "Future value of existing savings cannot be null.");
        if (futureGoalCost.signum() < 0) {
            throw new IllegalArgumentException("Future goal cost cannot be negative.");
        }
        if (futureValueExistingSavings.signum() < 0) {
            throw new IllegalArgumentException("Future value of existing savings cannot be negative.");
        }
        if (monthsToGoal < 0) {
            throw new IllegalArgumentException("Months to goal cannot be negative.");
        }
        Objects.requireNonNull(annualReturn, "Annual return cannot be null.");
        if (annualReturn.compareTo(BigDecimal.ONE.negate()) <= 0) {
            throw new IllegalArgumentException("Annual return must be greater than -1.");
        }

        BigDecimal amountToFund = futureGoalCost.subtract(futureValueExistingSavings);
        if (amountToFund.signum() <= 0) {
            return BigDecimal.ZERO;
        }
        if (monthsToGoal == 0) {
            throw new IllegalArgumentException(ZERO_MONTHS_ERROR);
        }

        BigDecimal accumulationFactor =
                ContributionAccumulationFactor.forMonths(annualReturn, monthsToGoal);
        if (accumulationFactor.signum() == 0) {
            throw new ArithmeticException("Contribution accumulation factor cannot be zero.");
        }
        return amountToFund.divide(accumulationFactor, MathContext.DECIMAL128);
    }
}
