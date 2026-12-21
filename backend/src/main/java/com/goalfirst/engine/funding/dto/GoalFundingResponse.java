package com.goalfirst.engine.funding.dto;

import java.math.BigDecimal;

public record GoalFundingResponse(
        BigDecimal existingSavings,
        BigDecimal plannedMonthlyContribution) {
}
