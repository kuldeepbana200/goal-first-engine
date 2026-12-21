package com.goalfirst.engine.funding.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record GoalFundingRequest(
        @NotNull @DecimalMin("0.00") BigDecimal existingSavings,
        @NotNull @DecimalMin("0.00") BigDecimal plannedMonthlyContribution) {
}
