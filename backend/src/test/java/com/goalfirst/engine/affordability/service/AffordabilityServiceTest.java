package com.goalfirst.engine.affordability.service;

import com.goalfirst.engine.affordability.model.AffordabilityInput;
import com.goalfirst.engine.affordability.model.AffordabilityStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AffordabilityServiceTest {

    private final AffordabilityService service = new AffordabilityService();

    @Test
    void calculatesMonthlySurplusAndAffordableContributionCap() {
        var result = service.calculate(input(
                "35000", "18000", "3000", "2000", "3000"));

        assertEquals(new BigDecimal("12000"), result.monthlySurplus());
        assertEquals(new BigDecimal("9000"), result.affordableContributionCap());
        assertEquals(AffordabilityStatus.CALCULATED, result.status());
        assertEquals(List.of(), result.missingFields());
    }

    @Test
    void returnsZeroCapWhenSurplusIsZeroOrNegative() {
        var zero = service.calculate(input("20000", "15000", "3000", "2000", "0"));
        var negative = service.calculate(input("19000", "15000", "3000", "2000", "0"));

        assertEquals(BigDecimal.ZERO, zero.monthlySurplus());
        assertEquals(BigDecimal.ZERO, zero.affordableContributionCap());
        assertEquals(new BigDecimal("-1000"), negative.monthlySurplus());
        assertEquals(BigDecimal.ZERO, negative.affordableContributionCap());
    }

    @Test
    void calculatesExactCapBoundaryAndSubtractsCashBuffer() {
        var exact = service.calculate(input("35000", "18000", "3000", "2000", "0"));
        var bufferExceedsSurplus = service.calculate(input("35000", "18000", "3000", "2000", "13000"));

        assertEquals(new BigDecimal("12000"), exact.affordableContributionCap());
        assertEquals(BigDecimal.ZERO, bufferExceedsSurplus.affordableContributionCap());
    }

    @Test
    void reportsEveryMissingFieldWithoutInventingAmounts() {
        var missingEssential = service.calculate(input("35000", null, "3000", "2000", "3000"));
        var missingEmi = service.calculate(input("35000", "18000", null, "2000", "3000"));
        var missingCommitments = service.calculate(input("35000", "18000", "3000", null, "3000"));
        var missingCashBuffer = service.calculate(input("35000", "18000", "3000", "2000", null));
        var missingProfile = service.calculate(AffordabilityInput.missing());

        assertEquals(AffordabilityStatus.INSUFFICIENT_DATA, missingEssential.status());
        assertEquals(List.of("essentialExpenses"), missingEssential.missingFields());
        assertEquals(List.of("emiTotal"), missingEmi.missingFields());
        assertEquals(List.of("otherCommitments"), missingCommitments.missingFields());
        assertEquals(List.of("cashBuffer"), missingCashBuffer.missingFields());
        assertEquals(
                List.of("monthlyNetIncome", "essentialExpenses", "emiTotal", "otherCommitments", "cashBuffer"),
                missingProfile.missingFields());
        for (var result : List.of(
                missingEssential, missingEmi, missingCommitments, missingCashBuffer, missingProfile)) {
            assertNull(result.monthlySurplus());
            assertNull(result.affordableContributionCap());
        }
    }

    @Test
    void treatsMissingIncomeAsIncompleteData() {
        var result = service.calculate(input(null, "18000", "3000", "2000", "3000"));

        assertEquals(AffordabilityStatus.INSUFFICIENT_DATA, result.status());
        assertEquals(List.of("monthlyNetIncome"), result.missingFields());
        assertNull(result.monthlySurplus());
        assertNull(result.affordableContributionCap());
    }

    @Test
    void rejectsNegativeAmountsAndNonPositiveIncome() {
        assertThrows(IllegalArgumentException.class,
                () -> input("-1", "0", "0", "0", "0"));
        assertThrows(IllegalArgumentException.class,
                () -> input("1", "-1", "0", "0", "0"));
        assertThrows(IllegalArgumentException.class,
                () -> input("1", "0", "-1", "0", "0"));
        assertThrows(IllegalArgumentException.class,
                () -> input("1", "0", "0", "-1", "0"));
        assertThrows(IllegalArgumentException.class,
                () -> input("1", "0", "0", "0", "-1"));
        assertThrows(IllegalArgumentException.class,
                () -> input("0", "0", "0", "0", "0"));
    }

    private AffordabilityInput input(
            String income,
            String expenses,
            String emi,
            String commitments,
            String cashBuffer) {
        return new AffordabilityInput(
                decimal(income),
                decimal(expenses),
                decimal(emi),
                decimal(commitments),
                decimal(cashBuffer));
    }

    private BigDecimal decimal(String value) {
        return value == null ? null : new BigDecimal(value);
    }
}
