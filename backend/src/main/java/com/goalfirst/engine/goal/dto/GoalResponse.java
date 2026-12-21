package com.goalfirst.engine.goal.dto;

import com.goalfirst.engine.funding.dto.GoalFundingResponse;
import com.goalfirst.engine.goal.enums.GoalPriority;
import com.goalfirst.engine.goal.enums.GoalType;
import com.goalfirst.engine.profile.dto.FinancialProfileResponse;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record GoalResponse(
        UUID goalId,
        UUID userId,
        String title,
        GoalType goalType,
        BigDecimal currentCost,
        LocalDate deadlineDate,
        boolean deadlineFlexible,
        GoalPriority priority,
        GoalFundingResponse goalFunding,
        FinancialProfileResponse financialProfile) {
}
