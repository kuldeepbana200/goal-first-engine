package com.goalfirst.engine.goal.service;

import com.goalfirst.engine.calculation.model.CalculationInput;
import com.goalfirst.engine.calculation.model.CalculationResult;
import com.goalfirst.engine.calculation.service.FinancialCalculationService;
import com.goalfirst.engine.common.exception.ResourceNotFoundException;
import com.goalfirst.engine.funding.entity.GoalFunding;
import com.goalfirst.engine.funding.repository.GoalFundingRepository;
import com.goalfirst.engine.goal.dto.GoalAnalysisRequest;
import com.goalfirst.engine.goal.entity.Goal;
import com.goalfirst.engine.goal.repository.GoalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
public class GoalAnalysisService {

    private final GoalRepository goalRepository;
    private final GoalFundingRepository goalFundingRepository;
    private final FinancialCalculationService calculationService;
    private final Clock clock;

    public GoalAnalysisService(
            GoalRepository goalRepository,
            GoalFundingRepository goalFundingRepository,
            FinancialCalculationService calculationService,
            Clock clock) {
        this.goalRepository = goalRepository;
        this.goalFundingRepository = goalFundingRepository;
        this.calculationService = calculationService;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public CalculationResult analyze(UUID goalId, GoalAnalysisRequest request) {
        Goal goal = goalRepository.findById(goalId)
                .orElseThrow(() -> new ResourceNotFoundException("Goal not found"));
        GoalFunding funding = goalFundingRepository.findByGoal_Id(goalId)
                .orElseThrow(() -> new ResourceNotFoundException("Funding information not found for goal"));

        LocalDate today = LocalDate.now(clock);
        if (goal.getTargetDate().isBefore(today)) {
            throw new IllegalArgumentException("Cannot analyze an expired goal.");
        }

        // ChronoUnit.MONTHS counts complete calendar months; a remaining partial month is excluded.
        long completeMonths = ChronoUnit.MONTHS.between(today, goal.getTargetDate());
        if (completeMonths > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Goal deadline exceeds the supported calculation horizon.");
        }
        int monthsToGoal = (int) completeMonths;
        CalculationInput input = new CalculationInput(
                goal.getCurrentCost(),
                request.annualInflation(),
                monthsToGoal,
                funding.getExistingSavings(),
                funding.getPlannedMonthlyContribution(),
                request.annualReturn());
        return calculationService.calculate(input);
    }
}
