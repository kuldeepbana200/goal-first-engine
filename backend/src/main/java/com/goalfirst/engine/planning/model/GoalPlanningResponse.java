package com.goalfirst.engine.planning.model;

import com.goalfirst.engine.affordability.model.AffordabilityResult;
import com.goalfirst.engine.affordability.model.GoalFeasibilityResult;
import com.goalfirst.engine.calculation.model.CalculationResult;

import java.util.UUID;

public record GoalPlanningResponse(
        UUID goalId,
        CalculationResult calculation,
        AffordabilityResult affordability,
        GoalFeasibilityResult feasibility) {
}
