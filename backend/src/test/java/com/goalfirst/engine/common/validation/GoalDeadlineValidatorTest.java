package com.goalfirst.engine.common.validation;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GoalDeadlineValidatorTest {

    private static final Clock CLOCK = Clock.fixed(
            Instant.parse("2024-01-15T12:00:00Z"),
            ZoneId.of("Asia/Kolkata"));
    private static final LocalDate TODAY = LocalDate.now(CLOCK);

    private final GoalDeadlineValidator validator = new GoalDeadlineValidator(CLOCK);

    @Test
    void acceptsExactSixAndThirtySixMonthBoundaries() {
        assertTrue(validator.isValid(TODAY.plusMonths(6), null));
        assertTrue(validator.isValid(TODAY.plusMonths(36), null));
    }

    @Test
    void rejectsOneDayOutsideEitherBoundary() {
        assertFalse(validator.isValid(TODAY.plusMonths(6).minusDays(1), null));
        assertFalse(validator.isValid(TODAY.plusMonths(36).plusDays(1), null));
    }

    @Test
    void nullIsHandledByNotNullRatherThanTheDeadlineValidator() {
        assertTrue(validator.isValid(null, null));
    }
}
