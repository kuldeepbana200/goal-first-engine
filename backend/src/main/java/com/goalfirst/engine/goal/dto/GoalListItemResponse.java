package com.goalfirst.engine.goal.dto;

import com.goalfirst.engine.funding.dto.GoalFundingResponse;
import com.goalfirst.engine.goal.enums.GoalPriority;
import com.goalfirst.engine.goal.enums.GoalType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record GoalListItemResponse(
        UUID goalId,
        String title,
        GoalType goalType,
        BigDecimal currentCost,
        LocalDate deadlineDate,
        boolean deadlineFlexible,
        GoalPriority priority,
        GoalFundingResponse goalFunding) {
}
