package com.goalfirst.engine.calculation.model;

import java.math.BigDecimal;
import java.util.Objects;

public record CalculationInput(
        BigDecimal currentGoalCost,
        BigDecimal annualInflation,
        int monthsToGoal,
        BigDecimal existingSavings,
        BigDecimal plannedMonthlyContribution,
        BigDecimal annualReturn) {

    public CalculationInput {
        Objects.requireNonNull(currentGoalCost, "Current goal cost cannot be null.");
        Objects.requireNonNull(annualInflation, "Annual inflation cannot be null.");
        Objects.requireNonNull(existingSavings, "Existing savings cannot be null.");
        Objects.requireNonNull(plannedMonthlyContribution, "Monthly contribution cannot be null.");
        Objects.requireNonNull(annualReturn, "Annual return cannot be null.");

        if (currentGoalCost.signum() < 0) {
            throw new IllegalArgumentException("Current goal cost cannot be negative.");
        }
        if (existingSavings.signum() < 0) {
            throw new IllegalArgumentException("Existing savings cannot be negative.");
        }
        if (plannedMonthlyContribution.signum() < 0) {
            throw new IllegalArgumentException("Monthly contribution cannot be negative.");
        }
        if (monthsToGoal < 0) {
            throw new IllegalArgumentException("Months to goal cannot be negative.");
        }
        if (annualInflation.compareTo(BigDecimal.ONE.negate()) <= 0) {
            throw new IllegalArgumentException("Annual inflation must be greater than -1.");
        }
        if (annualReturn.compareTo(BigDecimal.ONE.negate()) <= 0) {
            throw new IllegalArgumentException("Annual return must be greater than -1.");
        }
    }
}
