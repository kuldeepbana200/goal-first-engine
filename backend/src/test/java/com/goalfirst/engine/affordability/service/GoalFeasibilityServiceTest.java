package com.goalfirst.engine.affordability.service;

import com.goalfirst.engine.affordability.model.AffordabilityResult;
import com.goalfirst.engine.affordability.model.AffordabilityStatus;
import com.goalfirst.engine.affordability.model.FeasibilityAlternative;
import com.goalfirst.engine.affordability.model.FeasibilityReason;
import com.goalfirst.engine.affordability.model.FeasibilityStatus;
import com.goalfirst.engine.calculation.model.CalculationResult;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GoalFeasibilityServiceTest {

    private final GoalFeasibilityService service = new GoalFeasibilityService();

    @Test
    void currentContributionIsSufficientAndAffordable() {
        var result = service.assess(calculation("3500", "4000"), affordable("5000"), false);

        assertEquals(FeasibilityStatus.ACHIEVABLE, result.status());
        assertNull(result.adjustedMonthlyContribution());
        assertEquals(List.of(), result.alternatives());
    }

    @Test
    void contributionAtAffordableCapBoundaryIsAchievable() {
        var result = service.assess(calculation("5000", "5000"), affordable("5000"), false);

        assertEquals(FeasibilityStatus.ACHIEVABLE, result.status());
        assertEquals(new BigDecimal("5000"), result.plannedMonthlyContribution());
    }

    @Test
    void alreadyFundedGoalWithAffordablePlannedContributionIsAchievable() {
        var result = service.assess(calculation("0", "1500"), affordable("2000"), false);

        assertEquals(FeasibilityStatus.ACHIEVABLE, result.status());
        assertEquals(new BigDecimal("2000"), result.affordableContributionCap());
        assertNull(result.adjustedMonthlyContribution());
        assertEquals(List.of(FeasibilityReason.GOAL_ALREADY_FUNDED), result.reasonCodes());
        assertEquals(List.of(), result.alternatives());
    }

    @Test
    void alreadyFundedGoalWithUnaffordablePlannedContributionNeedsReduction() {
        var result = service.assess(calculation("0", "5000"), affordable("2000"), false);

        assertEquals(FeasibilityStatus.ACHIEVABLE_WITH_ADJUSTMENT, result.status());
        assertEquals(new BigDecimal("2000"), result.affordableContributionCap());
        assertEquals(BigDecimal.ZERO, result.adjustedMonthlyContribution());
        assertEquals(
                List.of(
                        FeasibilityReason.GOAL_ALREADY_FUNDED,
                        FeasibilityReason.PLANNED_CONTRIBUTION_EXCEEDS_AFFORDABILITY_CAP),
                result.reasonCodes());
        assertEquals(List.of(FeasibilityAlternative.REDUCE_CONTRIBUTION), result.alternatives());
        assertTrue(result.adjustedMonthlyContribution()
                .compareTo(result.affordableContributionCap()) <= 0);
    }

    @Test
    void alreadyFundedGoalAboveZeroCapStillAdjustsContributionToZero() {
        var result = service.assess(calculation("0", "100"), affordable("0"), false);

        assertEquals(FeasibilityStatus.ACHIEVABLE_WITH_ADJUSTMENT, result.status());
        assertEquals(BigDecimal.ZERO, result.adjustedMonthlyContribution());
        assertEquals(
                List.of(
                        FeasibilityReason.GOAL_ALREADY_FUNDED,
                        FeasibilityReason.PLANNED_CONTRIBUTION_EXCEEDS_AFFORDABILITY_CAP),
                result.reasonCodes());
        assertEquals(List.of(FeasibilityAlternative.REDUCE_CONTRIBUTION), result.alternatives());
    }

    @Test
    void lowerPlannedContributionCanBeAdjustedToRequiredAmount() {
        var result = service.assess(calculation("3500", "3000"), affordable("5000"), false);

        assertEquals(FeasibilityStatus.ACHIEVABLE_WITH_ADJUSTMENT, result.status());
        assertEquals(new BigDecimal("3500"), result.adjustedMonthlyContribution());
        assertEquals(List.of(FeasibilityAlternative.INCREASE_CONTRIBUTION), result.alternatives());
    }

    @Test
    void aboveCapPlannedContributionCanBeReducedToAffordableRequiredAmount() {
        var result = service.assess(calculation("3500", "7000"), affordable("5000"), false);

        assertEquals(FeasibilityStatus.ACHIEVABLE_WITH_ADJUSTMENT, result.status());
        assertEquals(new BigDecimal("3500"), result.adjustedMonthlyContribution());
        assertTrue(result.adjustedMonthlyContribution()
                .compareTo(result.affordableContributionCap()) <= 0);
        assertFalse(result.alternatives().contains(FeasibilityAlternative.INCREASE_CONTRIBUTION));
        assertEquals(
                List.of(FeasibilityReason.PLANNED_CONTRIBUTION_EXCEEDS_AFFORDABILITY_CAP),
                result.reasonCodes());
    }

    @Test
    void requiredContributionAboveCapIsNotFeasible() {
        var result = service.assess(calculation("6000", "3000"), affordable("5000"), false);

        assertEquals(FeasibilityStatus.NOT_CURRENTLY_FEASIBLE, result.status());
        assertNull(result.adjustedMonthlyContribution());
        assertEquals(
                List.of(
                        FeasibilityAlternative.REDUCE_GOAL_COST,
                        FeasibilityAlternative.REVISIT_GOAL),
                result.alternatives());
    }

    @Test
    void negativeSurplusIsNotFeasibleForPositiveRequiredContribution() {
        var result = service.assess(
                calculation("1", "0"),
                new AffordabilityResult(
                        new BigDecimal("-100"),
                        BigDecimal.ZERO,
                        AffordabilityStatus.CALCULATED,
                        List.of()),
                false);

        assertEquals(FeasibilityStatus.NOT_CURRENTLY_FEASIBLE, result.status());
    }

    @Test
    void missingAffordabilityDataRequestsTheMissingInformation() {
        var result = service.assess(
                calculation("3500", "3000"),
                new AffordabilityResult(
                        null,
                        null,
                        AffordabilityStatus.INSUFFICIENT_DATA,
                        List.of("emiTotal")),
                false);

        assertEquals(FeasibilityStatus.INSUFFICIENT_DATA, result.status());
        assertNull(result.affordableContributionCap());
        assertEquals(
                List.of(FeasibilityAlternative.REQUEST_MISSING_DATA),
                result.alternatives());
    }

    @Test
    void alreadyFundedGoalIsAchievableEvenIfAffordabilityIsUnknown() {
        var result = service.assess(
                calculation("0", "5000"),
                new AffordabilityResult(
                        null,
                        null,
                        AffordabilityStatus.INSUFFICIENT_DATA,
                        List.of("monthlyNetIncome")),
                false);

        assertEquals(FeasibilityStatus.ACHIEVABLE, result.status());
        assertNull(result.affordableContributionCap());
        assertNull(result.adjustedMonthlyContribution());
        assertEquals(List.of(FeasibilityReason.GOAL_ALREADY_FUNDED), result.reasonCodes());
        assertEquals(List.of(), result.alternatives());
    }

    @Test
    void flexibleDeadlineAddsExtensionAlternativeOnlyWhenNotFeasible() {
        var flexible = service.assess(calculation("6000", "3000"), affordable("5000"), true);
        var fixed = service.assess(calculation("6000", "3000"), affordable("5000"), false);

        assertEquals(
                List.of(
                        FeasibilityAlternative.REDUCE_GOAL_COST,
                        FeasibilityAlternative.EXTEND_DEADLINE,
                        FeasibilityAlternative.REVISIT_GOAL),
                flexible.alternatives());
        assertFalse(fixed.alternatives().contains(FeasibilityAlternative.EXTEND_DEADLINE));
    }

    @Test
    void adjustmentNeverExceedsTheAffordableCap() {
        var result = service.assess(calculation("3500", "1000"), affordable("3500"), false);

        assertEquals(0, result.adjustedMonthlyContribution()
                .compareTo(result.affordableContributionCap()));
    }

    private AffordabilityResult affordable(String cap) {
        return new AffordabilityResult(
                new BigDecimal("10000"),
                new BigDecimal(cap),
                AffordabilityStatus.CALCULATED,
                List.of());
    }

    private CalculationResult calculation(String required, String planned) {
        BigDecimal requiredAmount = new BigDecimal(required);
        BigDecimal plannedAmount = new BigDecimal(planned);
        return new CalculationResult(
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                requiredAmount,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                24,
                BigDecimal.ZERO,
                plannedAmount);
    }
}
