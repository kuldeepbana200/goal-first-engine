package com.goalfirst.engine.common.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Clock;
import java.time.LocalDate;

public class GoalDeadlineValidator implements ConstraintValidator<GoalDeadline, LocalDate> {

    private final Clock clock;

    @Autowired
    public GoalDeadlineValidator(Clock clock) {
        this.clock = clock;
    }

    @Override
    public boolean isValid(LocalDate deadline, ConstraintValidatorContext context) {
        if (deadline == null) {
            return true;
        }

        LocalDate today = LocalDate.now(clock);
        return !deadline.isBefore(today.plusMonths(6))
                && !deadline.isAfter(today.plusMonths(36));
    }
}
