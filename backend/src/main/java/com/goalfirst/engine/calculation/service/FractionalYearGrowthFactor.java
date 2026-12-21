package com.goalfirst.engine.calculation.service;

import java.math.BigDecimal;
import java.util.Objects;

final class FractionalYearGrowthFactor {

    private FractionalYearGrowthFactor() {
    }

    static void validateAnnualRate(BigDecimal annualRate) {
        Objects.requireNonNull(annualRate, "Annual rate cannot be null.");
        if (annualRate.compareTo(BigDecimal.ONE.negate()) <= 0) {
            throw new IllegalArgumentException("Annual rate must be greater than -1.");
        }
    }

    static BigDecimal forMonths(BigDecimal annualRate, int months) {
        validateAnnualRate(annualRate);
        if (months < 0) {
            throw new IllegalArgumentException("Months cannot be negative.");
        }

        double base = 1.0 + annualRate.doubleValue();
        if (!Double.isFinite(base) || base <= 0.0) {
            throw new IllegalArgumentException("Annual rate cannot be represented for growth calculation.");
        }

        double factor = Math.pow(base, months / 12.0);
        if (!Double.isFinite(factor) || factor <= 0.0) {
            throw new IllegalArgumentException("Growth factor is not finite and positive.");
        }
        return BigDecimal.valueOf(factor);
    }
}