package com.goalfirst.engine.affordability.service;

import com.goalfirst.engine.affordability.model.AffordabilityInput;
import com.goalfirst.engine.affordability.model.AffordabilityResult;
import com.goalfirst.engine.affordability.model.AffordabilityStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class AffordabilityService {

    public AffordabilityResult calculate(AffordabilityInput input) {
        Objects.requireNonNull(input, "Affordability input cannot be null.");

        List<String> missingFields = missingFields(input);
        if (!missingFields.isEmpty()) {
            return new AffordabilityResult(
                    null,
                    null,
                    AffordabilityStatus.INSUFFICIENT_DATA,
                    missingFields);
        }

        BigDecimal monthlySurplus = input.monthlyNetIncome()
                .subtract(input.essentialExpenses())
                .subtract(input.emiTotal())
                .subtract(input.otherCommitments());
        BigDecimal affordableContributionCap = monthlySurplus
                .subtract(input.cashBuffer())
                .max(BigDecimal.ZERO);

        return new AffordabilityResult(
                monthlySurplus,
                affordableContributionCap,
                AffordabilityStatus.CALCULATED,
                List.of());
    }

    private List<String> missingFields(AffordabilityInput input) {
        List<String> missing = new ArrayList<>();
        if (input.monthlyNetIncome() == null) {
            missing.add("monthlyNetIncome");
        }
        if (input.essentialExpenses() == null) {
            missing.add("essentialExpenses");
        }
        if (input.emiTotal() == null) {
            missing.add("emiTotal");
        }
        if (input.otherCommitments() == null) {
            missing.add("otherCommitments");
        }
        if (input.cashBuffer() == null) {
            missing.add("cashBuffer");
        }
        return List.copyOf(missing);
    }
}
