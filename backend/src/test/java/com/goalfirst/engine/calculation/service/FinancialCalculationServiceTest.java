package com.goalfirst.engine.calculation.service;

import com.goalfirst.engine.calculation.model.CalculationInput;
import com.goalfirst.engine.calculation.model.CalculationResult;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FinancialCalculationServiceTest {

    private final FinancialCalculationService service = new FinancialCalculationService();

    @Test
    void matchesAaravThreePercentAcceptanceScenario() {
        CalculationResult result = service.calculate(input("0.03"));

        assertEquals(new BigDecimal("132300.00"), result.futureGoalCost());
        assertEquals(new BigDecimal("42436.00"), result.futureValueExistingSavings());
        assertEquals(new BigDecimal("74079.49"), result.futureValueMonthlyContributions());
        assertEquals(new BigDecimal("116515.49"), result.projectedTotalFunds());
        assertEquals(new BigDecimal("15784.51"), result.fundingShortfall());
        assertEquals(new BigDecimal("3639.23"), result.requiredMonthlyContribution());
    }

    @Test
    void matchesAaravSevenPercentAcceptanceScenario() {
        CalculationResult result = service.calculate(input("0.07"));

        assertEquals(new BigDecimal("132300.00"), result.futureGoalCost());
        assertEquals(new BigDecimal("45796.00"), result.futureValueExistingSavings());
        assertEquals(new BigDecimal("76881.65"), result.futureValueMonthlyContributions());
        assertEquals(new BigDecimal("122677.65"), result.projectedTotalFunds());
        assertEquals(new BigDecimal("9622.35"), result.fundingShortfall());
        assertEquals(new BigDecimal("3375.47"), result.requiredMonthlyContribution());
    }

    @Test
    void preservesAssumptionsAndHandlesZeroFundingOrAlreadyFundedGoals() {
        CalculationResult zeroFunding = service.calculate(new CalculationInput(
                new BigDecimal("1000"), BigDecimal.ZERO, 12, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO));
        assertEquals(new BigDecimal("1000.00"), zeroFunding.futureGoalCost());
        assertEquals(new BigDecimal("0.00"), zeroFunding.futureValueMonthlyContributions());
        assertEquals(new BigDecimal("83.33"), zeroFunding.requiredMonthlyContribution());
        assertEquals(BigDecimal.ZERO, zeroFunding.annualInflation());
        assertEquals(12, zeroFunding.monthsToGoal());
        assertEquals(new BigDecimal("0.00"), zeroFunding.existingSavings());
        assertEquals(new BigDecimal("0.00"), zeroFunding.plannedMonthlyContribution());

        CalculationResult funded = service.calculate(new CalculationInput(
                new BigDecimal("1000"), BigDecimal.ZERO, 0,
                new BigDecimal("1000"), BigDecimal.ZERO, BigDecimal.ZERO));
        assertEquals(new BigDecimal("1000.00"), funded.projectedTotalFunds());
        assertEquals(new BigDecimal("0.00"), funded.fundingShortfall());
        assertEquals(new BigDecimal("0.00"), funded.requiredMonthlyContribution());
    }

    @Test
    void rejectsInvalidInput() {
        assertThrows(IllegalArgumentException.class, () -> new CalculationInput(
                new BigDecimal("-1"), BigDecimal.ZERO, 12, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class, () -> new CalculationInput(
                BigDecimal.ONE, BigDecimal.ZERO, 12, BigDecimal.ZERO, BigDecimal.ZERO,
                BigDecimal.ONE.negate()));
    }

    private CalculationInput input(String annualReturn) {
        return new CalculationInput(
                new BigDecimal("120000"),
                new BigDecimal("0.05"),
                24,
                new BigDecimal("40000"),
                new BigDecimal("3000"),
                new BigDecimal(annualReturn));
    }
}
