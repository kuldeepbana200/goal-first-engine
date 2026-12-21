package com.goalfirst.engine.profile.dto;

import com.goalfirst.engine.profile.enums.IncomeStability;
import com.goalfirst.engine.profile.enums.RiskPreference;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record FinancialProfileRequest(
        @NotNull @Digits(integer = 12, fraction = 2)
        @DecimalMin(value = "0.00", inclusive = false) BigDecimal monthlyNetIncome,
        @NotNull IncomeStability incomeStability,
        @Digits(integer = 12, fraction = 2) @DecimalMin("0.00") BigDecimal essentialExpenses,
        @Digits(integer = 12, fraction = 2) @DecimalMin("0.00") BigDecimal emiTotal,
        @Digits(integer = 12, fraction = 2) @DecimalMin("0.00") BigDecimal otherCommitments,
        @Digits(integer = 12, fraction = 2) @DecimalMin("0.00") BigDecimal cashBuffer,
        @Digits(integer = 12, fraction = 2) @DecimalMin("0.00") BigDecimal emergencyFundAmount,
        @NotNull RiskPreference riskPreference) {
}
