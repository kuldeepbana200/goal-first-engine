package com.goalfirst.engine.planning.service;

import com.goalfirst.engine.affordability.model.AffordabilityInput;
import com.goalfirst.engine.affordability.model.AffordabilityResult;
import com.goalfirst.engine.affordability.service.AffordabilityService;
import com.goalfirst.engine.affordability.service.GoalFeasibilityService;
import com.goalfirst.engine.calculation.model.CalculationInput;
import com.goalfirst.engine.calculation.model.CalculationResult;
import com.goalfirst.engine.calculation.service.FinancialCalculationService;
import com.goalfirst.engine.common.exception.ResourceNotFoundException;
import com.goalfirst.engine.funding.entity.GoalFunding;
import com.goalfirst.engine.funding.repository.GoalFundingRepository;
import com.goalfirst.engine.goal.dto.GoalAnalysisRequest;
import com.goalfirst.engine.goal.entity.Goal;
import com.goalfirst.engine.goal.enums.DeadlineFlexibility;
import com.goalfirst.engine.goal.repository.GoalRepository;
import com.goalfirst.engine.planning.model.GoalPlanningResponse;
import com.goalfirst.engine.profile.entity.FinancialProfile;
import com.goalfirst.engine.profile.repository.FinancialProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
public class GoalPlanningOrchestrator {

    private final GoalRepository goalRepository;
    private final GoalFundingRepository goalFundingRepository;
    private final FinancialProfileRepository financialProfileRepository;
    private final FinancialCalculationService calculationService;
    private final AffordabilityService affordabilityService;
    private final GoalFeasibilityService feasibilityService;
    private final Clock clock;

    public GoalPlanningOrchestrator(
            GoalRepository goalRepository,
            GoalFundingRepository goalFundingRepository,
            FinancialProfileRepository financialProfileRepository,
            FinancialCalculationService calculationService,
            AffordabilityService affordabilityService,
            GoalFeasibilityService feasibilityService,
            Clock clock) {
        this.goalRepository = goalRepository;
        this.goalFundingRepository = goalFundingRepository;
        this.financialProfileRepository = financialProfileRepository;
        this.calculationService = calculationService;
        this.affordabilityService = affordabilityService;
        this.feasibilityService = feasibilityService;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public GoalPlanningResponse analyze(UUID goalId, GoalAnalysisRequest request) {
        Goal goal = goalRepository.findById(goalId)
                .orElseThrow(() -> new ResourceNotFoundException("Goal not found"));
        GoalFunding funding = goalFundingRepository.findByGoal_Id(goalId)
                .orElseThrow(() -> new ResourceNotFoundException("Funding information not found for goal"));

        LocalDate today = LocalDate.now(clock);
        if (goal.getTargetDate().isBefore(today)) {
            throw new IllegalArgumentException("Cannot analyze an expired goal.");
        }

        long completeMonths = ChronoUnit.MONTHS.between(today, goal.getTargetDate());
        if (completeMonths > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Goal deadline exceeds the supported calculation horizon.");
        }
        CalculationInput input = new CalculationInput(
                goal.getCurrentCost(),
                request.annualInflation(),
                (int) completeMonths,
                funding.getExistingSavings(),
                funding.getPlannedMonthlyContribution(),
                request.annualReturn());
        CalculationResult calculation = calculationService.calculate(input);

        FinancialProfile profile = financialProfileRepository.findByUser_Id(goal.getUser().getId())
                .orElse(null);
        AffordabilityInput affordabilityInput = profile == null
                ? AffordabilityInput.missing()
                : new AffordabilityInput(
                        profile.getMonthlyNetIncome(),
                        profile.getEssentialExpenses(),
                        profile.getEmiTotal(),
                        profile.getOtherCommitments(),
                        profile.getCashBuffer());
        AffordabilityResult affordability = affordabilityService.calculate(affordabilityInput);
        var feasibility = feasibilityService.assess(
                calculation,
                affordability,
                goal.getDeadlineFlexibility() == DeadlineFlexibility.FLEXIBLE);

        return new GoalPlanningResponse(goalId, calculation, affordability, feasibility);
    }
}
