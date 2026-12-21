package com.goalfirst.engine.calculation.service;

import com.goalfirst.engine.calculation.model.CalculationInput;
import com.goalfirst.engine.calculation.model.CalculationResult;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

@Service
public class FinancialCalculationService {

    private static final int MONEY_SCALE = 2;
    private static final RoundingMode MONEY_ROUNDING = RoundingMode.HALF_UP;

    private final GoalCostCalculator goalCostCalculator = new GoalCostCalculator();
    private final ExistingSavingsCalculator existingSavingsCalculator = new ExistingSavingsCalculator();
    private final ContributionProjectionCalculator contributionProjectionCalculator =
            new ContributionProjectionCalculator();
    private final RequiredContributionCalculator requiredContributionCalculator =
            new RequiredContributionCalculator();

    public CalculationResult calculate(CalculationInput input) {
        Objects.requireNonNull(input, "Calculation input cannot be null.");
        BigDecimal futureGoalCost = goalCostCalculator.calculateFutureGoalCost(
                input.currentGoalCost(), input.annualInflation(), input.monthsToGoal());
        BigDecimal futureValueExistingSavings = existingSavingsCalculator.calculateFutureValue(
                input.existingSavings(), input.annualReturn(), input.monthsToGoal());
        BigDecimal futureValueMonthlyContributions = contributionProjectionCalculator.calculateFutureValue(
                input.plannedMonthlyContribution(), input.annualReturn(), input.monthsToGoal());
        BigDecimal projectedTotalFunds = futureValueExistingSavings.add(futureValueMonthlyContributions);
        BigDecimal fundingShortfall = futureGoalCost.subtract(projectedTotalFunds).max(BigDecimal.ZERO);
        BigDecimal requiredMonthlyContribution =
                requiredContributionCalculator.calculateRequiredMonthlyContribution(
                        futureGoalCost,
                        futureValueExistingSavings,
                        input.annualReturn(),
                        input.monthsToGoal());

        return new CalculationResult(
                money(futureGoalCost),
                money(futureValueExistingSavings),
                money(futureValueMonthlyContributions),
                money(projectedTotalFunds),
                money(fundingShortfall),
                money(requiredMonthlyContribution),
                money(input.currentGoalCost()),
                input.annualInflation(),
                input.annualReturn(),
                input.monthsToGoal(),
                money(input.existingSavings()),
                money(input.plannedMonthlyContribution()));
    }

    private BigDecimal money(BigDecimal amount) {
        return amount.setScale(MONEY_SCALE, MONEY_ROUNDING);
    }
}
