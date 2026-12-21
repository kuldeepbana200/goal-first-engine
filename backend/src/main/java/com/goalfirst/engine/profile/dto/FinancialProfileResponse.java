package com.goalfirst.engine.profile.dto;

import com.goalfirst.engine.profile.enums.IncomeStability;
import com.goalfirst.engine.profile.enums.RiskPreference;

import java.math.BigDecimal;
import java.util.UUID;

public record FinancialProfileResponse(
        UUID userId,
        BigDecimal monthlyNetIncome,
        IncomeStability incomeStability,
        BigDecimal essentialExpenses,
        BigDecimal emiTotal,
        BigDecimal otherCommitments,
        BigDecimal cashBuffer,
        BigDecimal emergencyFundAmount,
        RiskPreference riskPreference) {
}
