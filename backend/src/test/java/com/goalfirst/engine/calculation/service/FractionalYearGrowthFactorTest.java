package com.goalfirst.engine.calculation.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FractionalYearGrowthFactorTest {

    @Test
    void usesAnnualRateWithFractionalYearExponent() {
        assertEquals(0, FractionalYearGrowthFactor.forMonths(new BigDecimal("0.03"), 24)
                .compareTo(new BigDecimal("1.0609")));
        assertThrows(IllegalArgumentException.class,
                () -> FractionalYearGrowthFactor.forMonths(BigDecimal.ONE.negate(), 12));
        assertThrows(IllegalArgumentException.class,
                () -> FractionalYearGrowthFactor.forMonths(BigDecimal.ZERO, -1));
        assertThrows(IllegalArgumentException.class,
                () -> FractionalYearGrowthFactor.forMonths(new BigDecimal("1E+1000"), 12));
    }
}
