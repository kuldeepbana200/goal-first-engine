package com.goalfirst.engine.goal.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record GoalAnalysisRequest(
        @NotNull
        @DecimalMin(value = "-1", inclusive = false, message = "Annual inflation must be greater than -1.")
        BigDecimal annualInflation,
        @NotNull
        @DecimalMin(value = "-1", inclusive = false, message = "Annual return must be greater than -1.")
        BigDecimal annualReturn) {
}
