package com.goalfirst.engine.common.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.LocalDate;

public class GoalDeadlineValidator implements ConstraintValidator<GoalDeadline, LocalDate> {

    @Override
    public boolean isValid(LocalDate deadline, ConstraintValidatorContext context) {
        if (deadline == null) {
            return true;
        }

        LocalDate today = LocalDate.now();
        return !deadline.isBefore(today.plusMonths(6))
                && !deadline.isAfter(today.plusMonths(36));
    }
}
