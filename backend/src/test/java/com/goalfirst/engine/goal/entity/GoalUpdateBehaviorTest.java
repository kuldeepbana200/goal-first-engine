package com.goalfirst.engine.goal.entity;

import com.goalfirst.engine.funding.entity.GoalFunding;
import com.goalfirst.engine.goal.enums.DeadlineFlexibility;
import com.goalfirst.engine.goal.enums.GoalPriority;
import com.goalfirst.engine.goal.enums.GoalType;
import com.goalfirst.engine.user.entity.AppUser;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class GoalUpdateBehaviorTest {

    @Test
    void updateChangesEditableFieldsButPreservesIdentityOwnershipAndCreatedAt() {
        AppUser owner = new AppUser("Aarav", "aarav@example.test", 23);
        Goal goal = new Goal(
                owner,
                "Bike",
                GoalType.VEHICLE,
                new BigDecimal("120000"),
                LocalDate.now().plusMonths(24),
                DeadlineFlexibility.FIXED,
                GoalPriority.MEDIUM);
        UUID id = UUID.randomUUID();
        Instant createdAt = Instant.parse("2025-01-01T00:00:00Z");
        Instant oldUpdatedAt = Instant.parse("2025-01-02T00:00:00Z");
        ReflectionTestUtils.setField(goal, "id", id);
        ReflectionTestUtils.setField(goal, "createdAt", createdAt);
        ReflectionTestUtils.setField(goal, "updatedAt", oldUpdatedAt);

        LocalDate newDeadline = LocalDate.now().plusMonths(30);
        goal.updateGoalDetails(
                "Updated Bike",
                GoalType.VEHICLE,
                new BigDecimal("125000"),
                newDeadline,
                DeadlineFlexibility.FLEXIBLE,
                GoalPriority.HIGH);

        assertEquals(id, goal.getId());
        assertSame(owner, goal.getUser());
        assertEquals(createdAt, goal.getCreatedAt());
        assertNotEquals(oldUpdatedAt, goal.getUpdatedAt());
        assertEquals("Updated Bike", goal.getTitle());
        assertEquals(new BigDecimal("125000"), goal.getCurrentCost());
        assertEquals(newDeadline, goal.getTargetDate());
        assertEquals(DeadlineFlexibility.FLEXIBLE, goal.getDeadlineFlexibility());
        assertEquals(GoalPriority.HIGH, goal.getPriority());
    }

    @Test
    void fundingUpdatePreservesGoalAssociation() {
        Goal goal = org.mockito.Mockito.mock(Goal.class);
        GoalFunding funding = new GoalFunding(
                goal,
                new BigDecimal("40000"),
                new BigDecimal("3000"));

        funding.updateFundingDetails(new BigDecimal("45000"), new BigDecimal("3500"));

        assertSame(goal, funding.getGoal());
        assertEquals(new BigDecimal("45000"), funding.getExistingSavings());
        assertEquals(new BigDecimal("3500"), funding.getPlannedMonthlyContribution());
    }
}
