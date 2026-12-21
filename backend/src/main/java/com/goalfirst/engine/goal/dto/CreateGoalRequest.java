package com.goalfirst.engine.goal.dto;

import com.goalfirst.engine.common.validation.GoalDeadline;
import com.goalfirst.engine.funding.dto.GoalFundingRequest;
import com.goalfirst.engine.goal.enums.GoalPriority;
import com.goalfirst.engine.goal.enums.GoalType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateGoalRequest(
        @NotBlank @Size(max = 150) String title,
        @NotNull GoalType goalType,
        @NotNull @Digits(integer = 12, fraction = 2)
        @DecimalMin(value = "0.00", inclusive = false) BigDecimal currentCost,
        @NotNull @GoalDeadline LocalDate deadlineDate,
        @NotNull Boolean deadlineFlexible,
        @NotNull GoalPriority priority,
        @NotNull @Valid GoalFundingRequest goalFunding) {
}
