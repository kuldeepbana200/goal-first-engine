package com.goalfirst.engine.profile.entity;

import com.goalfirst.engine.profile.enums.IncomeStability;
import com.goalfirst.engine.profile.enums.RiskPreference;
import com.goalfirst.engine.user.entity.AppUser;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "financial_profiles")
public class FinancialProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private AppUser user;

    @Column(name = "monthly_net_income", nullable = false, precision = 14, scale = 2)
    private BigDecimal monthlyNetIncome;

    @Enumerated(EnumType.STRING)
    @Column(name = "income_stability", nullable = false, length = 24)
    private IncomeStability incomeStability;

    // Null means the user has not supplied this value. Do not replace unknown with zero.
    @Column(name = "essential_expenses", precision = 14, scale = 2)
    private BigDecimal essentialExpenses;

    @Column(name = "emi_total", precision = 14, scale = 2)
    private BigDecimal emiTotal;

    @Column(name = "other_commitments", precision = 14, scale = 2)
    private BigDecimal otherCommitments;

    @Column(name = "cash_buffer", precision = 14, scale = 2)
    private BigDecimal cashBuffer;

    @Column(name = "emergency_fund_amount", precision = 14, scale = 2)
    private BigDecimal emergencyFundAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "risk_preference", nullable = false, length = 24)
    private RiskPreference riskPreference;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected FinancialProfile() {
        // Required by JPA.
    }

    public FinancialProfile(
            AppUser user,
            BigDecimal monthlyNetIncome,
            IncomeStability incomeStability,
            BigDecimal essentialExpenses,
            BigDecimal emiTotal,
            BigDecimal otherCommitments,
            BigDecimal cashBuffer,
            BigDecimal emergencyFundAmount,
            RiskPreference riskPreference) {
        this.user = user;
        this.monthlyNetIncome = monthlyNetIncome;
        this.incomeStability = incomeStability;
        this.essentialExpenses = essentialExpenses;
        this.emiTotal = emiTotal;
        this.otherCommitments = otherCommitments;
        this.cashBuffer = cashBuffer;
        this.emergencyFundAmount = emergencyFundAmount;
        this.riskPreference = riskPreference;
    }

    public void updateFinancialDetails(
            BigDecimal monthlyNetIncome,
            IncomeStability incomeStability,
            BigDecimal essentialExpenses,
            BigDecimal emiTotal,
            BigDecimal otherCommitments,
            BigDecimal cashBuffer,
            BigDecimal emergencyFundAmount,
            RiskPreference riskPreference) {
        this.monthlyNetIncome = monthlyNetIncome;
        this.incomeStability = incomeStability;
        this.essentialExpenses = essentialExpenses;
        this.emiTotal = emiTotal;
        this.otherCommitments = otherCommitments;
        this.cashBuffer = cashBuffer;
        this.emergencyFundAmount = emergencyFundAmount;
        this.riskPreference = riskPreference;
    }

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public AppUser getUser() {
        return user;
    }

    public BigDecimal getMonthlyNetIncome() {
        return monthlyNetIncome;
    }

    public IncomeStability getIncomeStability() {
        return incomeStability;
    }

    public BigDecimal getEssentialExpenses() {
        return essentialExpenses;
    }

    public BigDecimal getEmiTotal() {
        return emiTotal;
    }

    public BigDecimal getOtherCommitments() {
        return otherCommitments;
    }

    public BigDecimal getCashBuffer() {
        return cashBuffer;
    }

    public BigDecimal getEmergencyFundAmount() {
        return emergencyFundAmount;
    }

    public RiskPreference getRiskPreference() {
        return riskPreference;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
