package com.goalfirst.engine.goal.entity;

import com.goalfirst.engine.goal.enums.DeadlineFlexibility;
import com.goalfirst.engine.goal.enums.GoalPriority;
import com.goalfirst.engine.goal.enums.GoalType;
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
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "goals")
public class Goal {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @Column(name = "title", nullable = false, length = 150)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(name = "goal_type", nullable = false, length = 40)
    private GoalType goalType;

    @Column(name = "current_cost", nullable = false, precision = 14, scale = 2)
    private BigDecimal currentCost;

    @Column(name = "target_date", nullable = false)
    private LocalDate targetDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "deadline_flexibility", nullable = false, length = 20)
    private DeadlineFlexibility deadlineFlexibility;

    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false, length = 20)
    private GoalPriority priority;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Goal() {
        // Required by JPA.
    }

    public Goal(
            AppUser user,
            String title,
            GoalType goalType,
            BigDecimal currentCost,
            LocalDate targetDate,
            DeadlineFlexibility deadlineFlexibility,
            GoalPriority priority) {
        this.user = user;
        this.title = title;
        this.goalType = goalType;
        this.currentCost = currentCost;
        this.targetDate = targetDate;
        this.deadlineFlexibility = deadlineFlexibility;
        this.priority = priority;
    }

    public void updateGoalDetails(
            String title,
            GoalType goalType,
            BigDecimal currentCost,
            LocalDate targetDate,
            DeadlineFlexibility deadlineFlexibility,
            GoalPriority priority) {
        this.title = title;
        this.goalType = goalType;
        this.currentCost = currentCost;
        this.targetDate = targetDate;
        this.deadlineFlexibility = deadlineFlexibility;
        this.priority = priority;
        this.updatedAt = Instant.now();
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

    public String getTitle() {
        return title;
    }

    public GoalType getGoalType() {
        return goalType;
    }

    public BigDecimal getCurrentCost() {
        return currentCost;
    }

    public LocalDate getTargetDate() {
        return targetDate;
    }

    public DeadlineFlexibility getDeadlineFlexibility() {
        return deadlineFlexibility;
    }

    public GoalPriority getPriority() {
        return priority;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
