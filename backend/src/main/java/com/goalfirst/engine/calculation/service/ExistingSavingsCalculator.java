package com.goalfirst.engine.calculation.service;

import java.math.BigDecimal;
import java.util.Objects;

public class ExistingSavingsCalculator {

    public BigDecimal calculateFutureValue(
            BigDecimal existingSavings,
            BigDecimal annualReturn,
            int monthsToGoal) {
        Objects.requireNonNull(existingSavings, "Existing savings cannot be null.");
        if (existingSavings.signum() < 0) {
            throw new IllegalArgumentException("Existing savings cannot be negative.");
        }
        return existingSavings.multiply(FractionalYearGrowthFactor.forMonths(annualReturn, monthsToGoal));
    }
}
