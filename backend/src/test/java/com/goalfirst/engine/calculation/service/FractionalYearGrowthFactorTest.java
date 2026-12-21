package com.goalfirst.engine.calculation.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class FractionalYearGrowthFactorTest {

    @Test
    void validatesAnnualRateIndependently() {
        assertDoesNotThrow(() ->
                FractionalYearGrowthFactor.validateAnnualRate(new BigDecimal("0.03")));
        assertThrows(NullPointerException.class,
                () -> FractionalYearGrowthFactor.validateAnnualRate(null));
        assertThrows(IllegalArgumentException.class,
                () -> FractionalYearGrowthFactor.validateAnnualRate(BigDecimal.ONE.negate()));
        assertThrows(IllegalArgumentException.class,
                () -> FractionalYearGrowthFactor.validateAnnualRate(new BigDecimal("-1.01")));
    }

    @Test
    void usesAnnualRateWithFractionalYearExponent() {
        assertEquals(0, FractionalYearGrowthFactor.forMonths(new BigDecimal("0.03"), 24)
                .compareTo(new BigDecimal("1.0609")));
        assertThrows(NullPointerException.class,
                () -> FractionalYearGrowthFactor.forMonths(null, 12));
        assertThrows(IllegalArgumentException.class,
                () -> FractionalYearGrowthFactor.forMonths(BigDecimal.ONE.negate(), 12));
        assertThrows(IllegalArgumentException.class,
                () -> FractionalYearGrowthFactor.forMonths(BigDecimal.ZERO, -1));
        assertThrows(IllegalArgumentException.class,
                () -> FractionalYearGrowthFactor.forMonths(new BigDecimal("1E+1000"), 12));
    }

    @Test
    void accumulationFactorValidatesRateWhenNoMonthsRemain() {
        assertEquals(0, ContributionAccumulationFactor.forMonths(BigDecimal.ZERO, 0)
                .compareTo(BigDecimal.ZERO));
        assertThrows(NullPointerException.class,
                () -> ContributionAccumulationFactor.forMonths(null, 0));
        assertThrows(IllegalArgumentException.class,
                () -> ContributionAccumulationFactor.forMonths(BigDecimal.ONE.negate(), 0));
    }
}
