package com.goalfirst.engine.goal.service;

import com.goalfirst.engine.calculation.model.CalculationInput;
import com.goalfirst.engine.calculation.service.FinancialCalculationService;
import com.goalfirst.engine.common.exception.ResourceNotFoundException;
import com.goalfirst.engine.funding.entity.GoalFunding;
import com.goalfirst.engine.funding.repository.GoalFundingRepository;
import com.goalfirst.engine.goal.dto.GoalAnalysisRequest;
import com.goalfirst.engine.goal.entity.Goal;
import com.goalfirst.engine.goal.enums.DeadlineFlexibility;
import com.goalfirst.engine.goal.enums.GoalPriority;
import com.goalfirst.engine.goal.enums.GoalType;
import com.goalfirst.engine.goal.repository.GoalRepository;
import com.goalfirst.engine.user.entity.AppUser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GoalAnalysisServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 21);
    private static final Clock CLOCK = Clock.fixed(
            Instant.parse("2026-12-21T12:00:00Z"), ZoneOffset.UTC);

    @Mock
    private GoalRepository goalRepository;

    @Mock
    private GoalFundingRepository goalFundingRepository;

    @Test
    void convertsDeadlineToCompleteCalendarMonthsAndOnlyReadsData() {
        UUID goalId = UUID.randomUUID();
        GoalAnalysisService service = service();
        Goal goal = goal(goalId, TODAY.plusDays(31));
        when(goalRepository.findById(goalId)).thenReturn(Optional.of(goal));
        when(goalFundingRepository.findByGoal_Id(goalId))
                .thenReturn(Optional.of(new GoalFunding(goal, new BigDecimal("1000"), BigDecimal.ZERO)));

        var result = service.analyze(goalId, request());

        assertEquals(1, result.monthsToGoal());
        assertEquals(new BigDecimal("1000.00"), result.existingSavings());
        verify(goalRepository, never()).save(org.mockito.ArgumentMatchers.any());
        verify(goalRepository, never()).delete(org.mockito.ArgumentMatchers.any(Goal.class));
        verify(goalFundingRepository, never()).save(org.mockito.ArgumentMatchers.any());
        verify(goalFundingRepository, never()).delete(org.mockito.ArgumentMatchers.any(GoalFunding.class));
    }

    @Test
    void excludesADeadlineBeforeTheNextCompleteMonth() {
        UUID goalId = UUID.randomUUID();
        Goal goal = goal(goalId, LocalDate.of(2027, 1, 20));
        when(goalRepository.findById(goalId)).thenReturn(Optional.of(goal));
        when(goalFundingRepository.findByGoal_Id(goalId))
                .thenReturn(Optional.of(new GoalFunding(goal, new BigDecimal("1000"), BigDecimal.ZERO)));

        var result = service().analyze(goalId, request());

        assertEquals(0, result.monthsToGoal());
    }

    @Test
    void rejectsExpiredGoalsAndUnknownGoalOrFunding() {
        UUID expiredId = UUID.randomUUID();
        Goal expired = goal(expiredId, TODAY.minusDays(1));
        when(goalRepository.findById(expiredId)).thenReturn(Optional.of(expired));
        when(goalFundingRepository.findByGoal_Id(expiredId))
                .thenReturn(Optional.of(new GoalFunding(expired, new BigDecimal("1000"), BigDecimal.ZERO)));
        assertEquals("Cannot analyze an expired goal.",
                assertThrows(IllegalArgumentException.class, () -> service().analyze(expiredId, request()))
                        .getMessage());

        UUID unknownId = UUID.randomUUID();
        when(goalRepository.findById(unknownId)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service().analyze(unknownId, request()));

        UUID noFundingId = UUID.randomUUID();
        Goal noFunding = goal(noFundingId, TODAY.plusMonths(1));
        when(goalRepository.findById(noFundingId)).thenReturn(Optional.of(noFunding));
        when(goalFundingRepository.findByGoal_Id(noFundingId)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service().analyze(noFundingId, request()));
    }

    private GoalAnalysisService service() {
        return new GoalAnalysisService(
                goalRepository,
                goalFundingRepository,
                new FinancialCalculationService(),
                CLOCK);
    }

    private Goal goal(UUID goalId, LocalDate targetDate) {
        return new Goal(
                new AppUser("Aarav", "aarav@example.test", 23),
                "Bike",
                GoalType.VEHICLE,
                new BigDecimal("1000"),
                targetDate,
                DeadlineFlexibility.FIXED,
                GoalPriority.HIGH);
    }

    private GoalAnalysisRequest request() {
        return new GoalAnalysisRequest(BigDecimal.ZERO, BigDecimal.ZERO);
    }
}
