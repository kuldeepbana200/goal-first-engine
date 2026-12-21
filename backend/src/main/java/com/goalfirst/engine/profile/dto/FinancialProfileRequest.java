package com.goalfirst.engine.profile.dto;

import com.goalfirst.engine.profile.enums.IncomeStability;
import com.goalfirst.engine.profile.enums.RiskPreference;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record FinancialProfileRequest(
        @NotNull @DecimalMin(value = "0.00", inclusive = false) BigDecimal monthlyNetIncome,
        @NotNull IncomeStability incomeStability,
        @DecimalMin("0.00") BigDecimal essentialExpenses,
        @DecimalMin("0.00") BigDecimal emiTotal,
        @DecimalMin("0.00") BigDecimal otherCommitments,
        @DecimalMin("0.00") BigDecimal cashBuffer,
        @DecimalMin("0.00") BigDecimal emergencyFundAmount,
        @NotNull RiskPreference riskPreference) {
}
