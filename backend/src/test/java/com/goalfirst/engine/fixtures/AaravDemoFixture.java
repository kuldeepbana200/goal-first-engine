package com.goalfirst.engine.fixtures;

import com.goalfirst.engine.funding.dto.GoalFundingRequest;
import com.goalfirst.engine.goal.dto.CreateGoalRequest;
import com.goalfirst.engine.goal.enums.GoalPriority;
import com.goalfirst.engine.goal.enums.GoalType;
import com.goalfirst.engine.profile.dto.FinancialProfileRequest;
import com.goalfirst.engine.profile.enums.IncomeStability;
import com.goalfirst.engine.profile.enums.RiskPreference;
import com.goalfirst.engine.user.dto.CreateUserRequest;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class AaravDemoFixture {

    private AaravDemoFixture() {
    }

    public static CreateUserRequest user(String suppliedEmail) {
        return new CreateUserRequest("Aarav", suppliedEmail, 23);
    }

    public static FinancialProfileRequest financialProfile() {
        return new FinancialProfileRequest(
                new BigDecimal("35000"),
                IncomeStability.UNKNOWN,
                null,
                null,
                null,
                null,
                null,
                RiskPreference.NOT_PROVIDED);
    }

    public static CreateGoalRequest bikeGoal(boolean deadlineFlexible, GoalPriority suppliedPriority) {
        return new CreateGoalRequest(
                "Bike",
                GoalType.VEHICLE,
                new BigDecimal("120000"),
                LocalDate.now().plusMonths(24),
                deadlineFlexible,
                suppliedPriority,
                new GoalFundingRequest(new BigDecimal("40000"), new BigDecimal("3000")));
    }
}
