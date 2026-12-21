package com.goalfirst.engine.fixtures;

import com.goalfirst.engine.goal.enums.GoalPriority;
import com.goalfirst.engine.goal.enums.GoalType;
import com.goalfirst.engine.profile.enums.IncomeStability;
import com.goalfirst.engine.profile.enums.RiskPreference;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class AaravDemoFixtureTest {

    @Test
    void containsOnlySuppliedFinancialValuesAndRequiresUnprovidedGoalDetails() {
        var user = AaravDemoFixture.user("test@example.test");
        var profile = AaravDemoFixture.financialProfile();
        var goal = AaravDemoFixture.bikeGoal(false, GoalPriority.HIGH);

        assertEquals("Aarav", user.name());
        assertEquals(23, user.age());
        assertEquals(new BigDecimal("35000"), profile.monthlyNetIncome());
        assertEquals(IncomeStability.UNKNOWN, profile.incomeStability());
        assertNull(profile.essentialExpenses());
        assertNull(profile.emiTotal());
        assertNull(profile.otherCommitments());
        assertNull(profile.emergencyFundAmount());
        assertEquals(RiskPreference.NOT_PROVIDED, profile.riskPreference());
        assertEquals(GoalType.VEHICLE, goal.goalType());
        assertEquals(new BigDecimal("120000"), goal.currentCost());
        assertEquals(LocalDate.now().plusMonths(24), goal.deadlineDate());
        assertEquals(new BigDecimal("40000"), goal.goalFunding().existingSavings());
        assertEquals(new BigDecimal("3000"), goal.goalFunding().plannedMonthlyContribution());
    }
}
