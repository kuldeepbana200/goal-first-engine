package com.goalfirst.engine.funding.entity;

import com.goalfirst.engine.goal.entity.Goal;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
@Table(name = "goal_funding")
public class GoalFunding {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "goal_id", nullable = false, unique = true)
    private Goal goal;

    @Column(name = "existing_savings", nullable = false, precision = 14, scale = 2)
    private BigDecimal existingSavings;

    @Column(name = "planned_monthly_contribution", nullable = false, precision = 14, scale = 2)
    private BigDecimal plannedMonthlyContribution;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected GoalFunding() {
        // Required by JPA.
    }

    public GoalFunding(Goal goal, BigDecimal existingSavings, BigDecimal plannedMonthlyContribution) {
        this.goal = goal;
        this.existingSavings = existingSavings;
        this.plannedMonthlyContribution = plannedMonthlyContribution;
    }

    public void updateFundingDetails(
            BigDecimal existingSavings,
            BigDecimal plannedMonthlyContribution) {
        this.existingSavings = existingSavings;
        this.plannedMonthlyContribution = plannedMonthlyContribution;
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

    public Goal getGoal() {
        return goal;
    }

    public BigDecimal getExistingSavings() {
        return existingSavings;
    }

    public BigDecimal getPlannedMonthlyContribution() {
        return plannedMonthlyContribution;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
