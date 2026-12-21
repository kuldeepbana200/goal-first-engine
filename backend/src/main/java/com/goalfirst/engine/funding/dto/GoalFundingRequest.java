package com.goalfirst.engine.funding.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record GoalFundingRequest(
        @NotNull @Digits(integer = 12, fraction = 2) @DecimalMin("0.00") BigDecimal existingSavings,
        @NotNull @Digits(integer = 12, fraction = 2) @DecimalMin("0.00") BigDecimal plannedMonthlyContribution) {
}
