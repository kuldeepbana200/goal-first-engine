package com.goalfirst.engine.affordability.service;

import com.goalfirst.engine.affordability.model.AffordabilityResult;
import com.goalfirst.engine.affordability.model.AffordabilityStatus;
import com.goalfirst.engine.affordability.model.FeasibilityAlternative;
import com.goalfirst.engine.affordability.model.FeasibilityReason;
import com.goalfirst.engine.affordability.model.FeasibilityStatus;
import com.goalfirst.engine.affordability.model.GoalFeasibilityResult;
import com.goalfirst.engine.calculation.model.CalculationResult;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class GoalFeasibilityService {

    public GoalFeasibilityResult assess(
            CalculationResult calculation,
            AffordabilityResult affordability,
            boolean deadlineFlexible) {
        Objects.requireNonNull(calculation, "Calculation result cannot be null.");
        Objects.requireNonNull(affordability, "Affordability result cannot be null.");

        BigDecimal required = calculation.requiredMonthlyContribution();
        BigDecimal planned = calculation.plannedMonthlyContribution();
        if (required == null || required.signum() < 0) {
            throw new IllegalArgumentException("Required monthly contribution must be non-negative.");
        }
        if (planned == null || planned.signum() < 0) {
            throw new IllegalArgumentException("Planned monthly contribution must be non-negative.");
        }

        if (required.signum() == 0) {
            if (affordability.status() == AffordabilityStatus.INSUFFICIENT_DATA) {
                return result(
                        FeasibilityStatus.ACHIEVABLE,
                        required,
                        planned,
                        null,
                        null,
                        List.of(),
                        List.of(FeasibilityReason.GOAL_ALREADY_FUNDED));
            }

            BigDecimal affordableCap = Objects.requireNonNull(
                    affordability.affordableContributionCap(),
                    "Affordable contribution cap is required when affordability is calculated.");
            if (planned.compareTo(affordableCap) > 0) {
                return result(
                        FeasibilityStatus.ACHIEVABLE_WITH_ADJUSTMENT,
                        required,
                        planned,
                        affordableCap,
                        BigDecimal.ZERO,
                        List.of(FeasibilityAlternative.REDUCE_CONTRIBUTION),
                        List.of(
                                FeasibilityReason.GOAL_ALREADY_FUNDED,
                                FeasibilityReason.PLANNED_CONTRIBUTION_EXCEEDS_AFFORDABILITY_CAP));
            }

            return result(
                    FeasibilityStatus.ACHIEVABLE,
                    required,
                    planned,
                    affordableCap,
                    null,
                    List.of(),
                    List.of(FeasibilityReason.GOAL_ALREADY_FUNDED));
        }

        if (affordability.status() == AffordabilityStatus.INSUFFICIENT_DATA) {
            return result(
                    FeasibilityStatus.INSUFFICIENT_DATA,
                    required,
                    planned,
                    null,
                    null,
                    List.of(FeasibilityAlternative.REQUEST_MISSING_DATA),
                    List.of(FeasibilityReason.AFFORDABILITY_DATA_IS_INCOMPLETE));
        }

        BigDecimal affordableCap = Objects.requireNonNull(
                affordability.affordableContributionCap(),
                "Affordable contribution cap is required when affordability is calculated.");
        if (required.compareTo(affordableCap) > 0) {
            List<FeasibilityAlternative> alternatives = new ArrayList<>();
            alternatives.add(FeasibilityAlternative.REDUCE_GOAL_COST);
            if (deadlineFlexible) {
                alternatives.add(FeasibilityAlternative.EXTEND_DEADLINE);
            }
            alternatives.add(FeasibilityAlternative.REVISIT_GOAL);
            return result(
                    FeasibilityStatus.NOT_CURRENTLY_FEASIBLE,
                    required,
                    planned,
                    affordableCap,
                    null,
                    alternatives,
                    List.of(FeasibilityReason.REQUIRED_CONTRIBUTION_EXCEEDS_AFFORDABILITY_CAP));
        }

        if (planned.compareTo(required) >= 0 && planned.compareTo(affordableCap) <= 0) {
            return result(
                    FeasibilityStatus.ACHIEVABLE,
                    required,
                    planned,
                    affordableCap,
                    null,
                    List.of(),
                    List.of(FeasibilityReason.CURRENT_CONTRIBUTION_IS_SUFFICIENT_AND_AFFORDABLE));
        }

        List<FeasibilityAlternative> alternatives = planned.compareTo(required) < 0
                ? List.of(FeasibilityAlternative.INCREASE_CONTRIBUTION)
                : List.of();
        FeasibilityReason reason = planned.compareTo(required) < 0
                ? FeasibilityReason.PLANNED_CONTRIBUTION_BELOW_REQUIRED_AMOUNT
                : FeasibilityReason.PLANNED_CONTRIBUTION_EXCEEDS_AFFORDABILITY_CAP;
        return result(
                FeasibilityStatus.ACHIEVABLE_WITH_ADJUSTMENT,
                required,
                planned,
                affordableCap,
                required,
                alternatives,
                List.of(reason));
    }

    private GoalFeasibilityResult result(
            FeasibilityStatus status,
            BigDecimal required,
            BigDecimal planned,
            BigDecimal affordableCap,
            BigDecimal adjusted,
            List<FeasibilityAlternative> alternatives,
            List<FeasibilityReason> reasons) {
        return new GoalFeasibilityResult(
                status,
                required,
                planned,
                affordableCap,
                adjusted,
                alternatives,
                reasons);
    }
}
