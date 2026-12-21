package com.goalfirst.engine.affordability.model;

import java.math.BigDecimal;

public record AffordabilityInput(
        BigDecimal monthlyNetIncome,
        BigDecimal essentialExpenses,
        BigDecimal emiTotal,
        BigDecimal otherCommitments,
        BigDecimal cashBuffer) {

    public AffordabilityInput {
        validateNonNegative(essentialExpenses, "Essential expenses");
        validateNonNegative(emiTotal, "EMI total");
        validateNonNegative(otherCommitments, "Other commitments");
        validateNonNegative(cashBuffer, "Cash buffer");
        if (monthlyNetIncome != null && monthlyNetIncome.signum() <= 0) {
            throw new IllegalArgumentException("Monthly net income must be positive.");
        }
    }

    public static AffordabilityInput missing() {
        return new AffordabilityInput(null, null, null, null, null);
    }

    private static void validateNonNegative(BigDecimal amount, String fieldName) {
        if (amount != null && amount.signum() < 0) {
            throw new IllegalArgumentException(fieldName + " cannot be negative.");
        }
    }
}
