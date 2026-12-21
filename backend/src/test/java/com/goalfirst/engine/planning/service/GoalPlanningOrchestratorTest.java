package com.goalfirst.engine.planning.service;

import com.goalfirst.engine.calculation.model.CalculationInput;
import com.goalfirst.engine.calculation.model.CalculationResult;
import com.goalfirst.engine.calculation.service.FinancialCalculationService;
import com.goalfirst.engine.affordability.service.AffordabilityService;
import com.goalfirst.engine.affordability.service.GoalFeasibilityService;
import com.goalfirst.engine.common.exception.ResourceNotFoundException;
import com.goalfirst.engine.funding.entity.GoalFunding;
import com.goalfirst.engine.funding.repository.GoalFundingRepository;
import com.goalfirst.engine.goal.dto.GoalAnalysisRequest;
import com.goalfirst.engine.goal.entity.Goal;
import com.goalfirst.engine.goal.enums.DeadlineFlexibility;
import com.goalfirst.engine.goal.enums.GoalPriority;
import com.goalfirst.engine.goal.enums.GoalType;
import com.goalfirst.engine.goal.repository.GoalRepository;
import com.goalfirst.engine.planning.model.GoalPlanningResponse;
import com.goalfirst.engine.profile.entity.FinancialProfile;
import com.goalfirst.engine.profile.enums.IncomeStability;
import com.goalfirst.engine.profile.enums.RiskPreference;
import com.goalfirst.engine.profile.repository.FinancialProfileRepository;
import com.goalfirst.engine.user.entity.AppUser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GoalPlanningOrchestratorTest {

    private static final Clock CLOCK = Clock.fixed(
            Instant.parse("2024-01-15T12:00:00Z"),
            ZoneId.of("Asia/Kolkata"));

    @Mock
    private GoalRepository goalRepository;

    @Mock
    private GoalFundingRepository goalFundingRepository;

    @Mock
    private FinancialProfileRepository financialProfileRepository;

    @Mock
    private FinancialCalculationService calculationService;

    @Test
    void preservesCalculationAndCombinesProfileAffordabilityAndFeasibility() {
        UUID userId = UUID.randomUUID();
        UUID goalId = UUID.randomUUID();
        Goal goal = goal(userId, LocalDate.of(2026, 1, 15), DeadlineFlexibility.FLEXIBLE);
        GoalFunding funding = new GoalFunding(
                goal,
                new BigDecimal("40000"),
                new BigDecimal("3000"));
        CalculationResult calculation = aaravCalculation();
        when(goalRepository.findById(goalId)).thenReturn(Optional.of(goal));
        when(goalFundingRepository.findByGoal_Id(goalId)).thenReturn(Optional.of(funding));
        when(financialProfileRepository.findByUser_Id(userId)).thenReturn(Optional.of(profile()));
        when(calculationService.calculate(any(CalculationInput.class))).thenReturn(calculation);

        GoalPlanningResponse response = orchestrator().analyze(goalId, request());

        assertSame(calculation, response.calculation());
        assertEquals(new BigDecimal("12000"), response.affordability().monthlySurplus());
        assertEquals(new BigDecimal("9000"), response.affordability().affordableContributionCap());
        assertEquals("CALCULATED", response.affordability().status().name());
        assertEquals("ACHIEVABLE_WITH_ADJUSTMENT", response.feasibility().status().name());
        assertEquals(new BigDecimal("3639.23"), response.feasibility().adjustedMonthlyContribution());
        assertEquals(List.of("INCREASE_CONTRIBUTION"),
                response.feasibility().alternatives().stream().map(Enum::name).toList());

        ArgumentCaptor<CalculationInput> input = ArgumentCaptor.forClass(CalculationInput.class);
        verify(calculationService).calculate(input.capture());
        assertEquals(new BigDecimal("120000"), input.getValue().currentGoalCost());
        assertEquals(new BigDecimal("0.05"), input.getValue().annualInflation());
        assertEquals(24, input.getValue().monthsToGoal());
        assertEquals(new BigDecimal("40000"), input.getValue().existingSavings());
        assertEquals(new BigDecimal("3000"), input.getValue().plannedMonthlyContribution());
        assertEquals(new BigDecimal("0.03"), input.getValue().annualReturn());

        verify(goalRepository, never()).save(any(Goal.class));
        verify(goalRepository, never()).delete(any(Goal.class));
        verify(goalFundingRepository, never()).save(any(GoalFunding.class));
        verify(goalFundingRepository, never()).delete(any(GoalFunding.class));
    }

    @Test
    void missingProfileReturnsCalculationAndInsufficientDataInsteadOfFailing() {
        UUID userId = UUID.randomUUID();
        UUID goalId = UUID.randomUUID();
        Goal goal = goal(userId, LocalDate.of(2026, 1, 15), DeadlineFlexibility.FIXED);
        CalculationResult calculation = aaravCalculation();
        when(goalRepository.findById(goalId)).thenReturn(Optional.of(goal));
        when(goalFundingRepository.findByGoal_Id(goalId)).thenReturn(Optional.of(
                new GoalFunding(goal, new BigDecimal("40000"), new BigDecimal("3000"))));
        when(financialProfileRepository.findByUser_Id(userId)).thenReturn(Optional.empty());
        when(calculationService.calculate(any(CalculationInput.class))).thenReturn(calculation);

        GoalPlanningResponse response = orchestrator().analyze(goalId, request());

        assertSame(calculation, response.calculation());
        assertEquals("INSUFFICIENT_DATA", response.affordability().status().name());
        assertEquals(
                List.of("monthlyNetIncome", "essentialExpenses", "emiTotal", "otherCommitments", "cashBuffer"),
                response.affordability().missingFields());
        assertNull(response.affordability().monthlySurplus());
        assertEquals("INSUFFICIENT_DATA", response.feasibility().status().name());
        assertEquals(List.of("REQUEST_MISSING_DATA"),
                response.feasibility().alternatives().stream().map(Enum::name).toList());
    }

    @Test
    void returnsNotFoundForUnknownGoalOrMissingFunding() {
        UUID unknownGoalId = UUID.randomUUID();
        when(goalRepository.findById(unknownGoalId)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> orchestrator().analyze(unknownGoalId, request()));
        verify(goalFundingRepository, never()).findByGoal_Id(unknownGoalId);

        UUID noFundingGoalId = UUID.randomUUID();
        Goal goal = goal(UUID.randomUUID(), LocalDate.of(2026, 1, 15), DeadlineFlexibility.FIXED);
        when(goalRepository.findById(noFundingGoalId)).thenReturn(Optional.of(goal));
        when(goalFundingRepository.findByGoal_Id(noFundingGoalId)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> orchestrator().analyze(noFundingGoalId, request()));
        verify(financialProfileRepository, never()).findByUser_Id(any());
        verify(calculationService, never()).calculate(any());
    }

    @Test
    void rejectsExpiredGoalsBeforeCalculating() {
        UUID goalId = UUID.randomUUID();
        Goal goal = goal(UUID.randomUUID(), LocalDate.of(2024, 1, 14), DeadlineFlexibility.FIXED);
        when(goalRepository.findById(goalId)).thenReturn(Optional.of(goal));
        when(goalFundingRepository.findByGoal_Id(goalId)).thenReturn(Optional.of(
                new GoalFunding(goal, BigDecimal.ZERO, BigDecimal.ZERO)));

        assertEquals(
                "Cannot analyze an expired goal.",
                assertThrows(IllegalArgumentException.class,
                        () -> orchestrator().analyze(goalId, request())).getMessage());
        verify(calculationService, never()).calculate(any());
    }

    private GoalPlanningOrchestrator orchestrator() {
        return new GoalPlanningOrchestrator(
                goalRepository,
                goalFundingRepository,
                financialProfileRepository,
                calculationService,
                new AffordabilityService(),
                new GoalFeasibilityService(),
                CLOCK);
    }

    private Goal goal(UUID userId, LocalDate deadline, DeadlineFlexibility flexibility) {
        AppUser user = org.mockito.Mockito.mock(AppUser.class);
        org.mockito.Mockito.lenient().when(user.getId()).thenReturn(userId);
        return new Goal(
                user,
                "Bike",
                GoalType.VEHICLE,
                new BigDecimal("120000"),
                deadline,
                flexibility,
                GoalPriority.HIGH);
    }

    private FinancialProfile profile() {
        AppUser user = org.mockito.Mockito.mock(AppUser.class);
        return new FinancialProfile(
                user,
                new BigDecimal("35000"),
                IncomeStability.STABLE,
                new BigDecimal("18000"),
                new BigDecimal("3000"),
                new BigDecimal("2000"),
                new BigDecimal("3000"),
                null,
                RiskPreference.NOT_PROVIDED);
    }

    private CalculationResult aaravCalculation() {
        return new CalculationResult(
                new BigDecimal("132300.00"),
                new BigDecimal("42436.00"),
                new BigDecimal("74079.49"),
                new BigDecimal("116515.49"),
                new BigDecimal("15784.51"),
                new BigDecimal("3639.23"),
                new BigDecimal("120000.00"),
                new BigDecimal("0.05"),
                new BigDecimal("0.03"),
                24,
                new BigDecimal("40000.00"),
                new BigDecimal("3000.00"));
    }

    private GoalAnalysisRequest request() {
        return new GoalAnalysisRequest(new BigDecimal("0.05"), new BigDecimal("0.03"));
    }
}
