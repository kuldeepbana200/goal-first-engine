package com.goalfirst.engine.common.validation;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GoalDeadlineValidatorTest {

    private final GoalDeadlineValidator validator = new GoalDeadlineValidator();

    @Test
    void acceptsSixAndThirtySixMonthBoundaries() {
        LocalDate today = LocalDate.now();

        assertTrue(validator.isValid(today.plusMonths(6), null));
        assertTrue(validator.isValid(today.plusMonths(36), null));
    }

    @Test
    void rejectsDatesBeforeSixMonthsAndAfterThirtySixMonths() {
        LocalDate today = LocalDate.now();

        assertFalse(validator.isValid(today.plusMonths(5), null));
        assertFalse(validator.isValid(today.plusMonths(37), null));
    }

    @Test
    void acceptsMonthEndAndLeapYearCalendarDates() {
        LocalDate monthEnd = LocalDate.now().plusMonths(6).withDayOfMonth(
                LocalDate.now().plusMonths(6).lengthOfMonth());
        LocalDate leapDay = nextLeapDay();

        assertTrue(validator.isValid(monthEnd, null));
        assertTrue(validator.isValid(leapDay, null));
    }

    @Test
    void nullIsHandledByNotNullRatherThanTheDeadlineValidator() {
        assertTrue(validator.isValid(null, null));
    }

    private LocalDate nextLeapDay() {
        int year = LocalDate.now().getYear();
        if (!LocalDate.now().isLeapYear()) {
            while (!java.time.Year.isLeap(year)) {
                year++;
            }
        } else if (LocalDate.now().getMonthValue() > 2
                || (LocalDate.now().getMonthValue() == 2 && LocalDate.now().getDayOfMonth() >= 29)) {
            year++;
            while (!java.time.Year.isLeap(year)) {
                year++;
            }
        }
        return LocalDate.of(year, 2, 29);
    }
}
