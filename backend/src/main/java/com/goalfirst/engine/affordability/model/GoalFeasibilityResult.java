package com.goalfirst.engine.affordability.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

public record GoalFeasibilityResult(
        FeasibilityStatus status,
        BigDecimal requiredMonthlyContribution,
        BigDecimal plannedMonthlyContribution,
        BigDecimal affordableContributionCap,
        BigDecimal adjustedMonthlyContribution,
        List<FeasibilityAlternative> alternatives,
        List<FeasibilityReason> reasonCodes) {

    public GoalFeasibilityResult {
        Objects.requireNonNull(status, "Feasibility status cannot be null.");
        alternatives = List.copyOf(Objects.requireNonNull(alternatives, "Alternatives cannot be null."));
        reasonCodes = List.copyOf(Objects.requireNonNull(reasonCodes, "Reason codes cannot be null."));
    }
}
