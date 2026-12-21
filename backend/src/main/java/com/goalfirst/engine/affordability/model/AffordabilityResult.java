package com.goalfirst.engine.affordability.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

public record AffordabilityResult(
        BigDecimal monthlySurplus,
        BigDecimal affordableContributionCap,
        AffordabilityStatus status,
        List<String> missingFields) {

    public AffordabilityResult {
        Objects.requireNonNull(status, "Affordability status cannot be null.");
        missingFields = List.copyOf(Objects.requireNonNull(missingFields, "Missing fields cannot be null."));
    }
}
