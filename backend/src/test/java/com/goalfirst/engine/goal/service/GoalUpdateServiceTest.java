package com.goalfirst.engine.goal.service;

import com.goalfirst.engine.common.exception.ResourceNotFoundException;
import com.goalfirst.engine.funding.dto.GoalFundingRequest;
import com.goalfirst.engine.funding.entity.GoalFunding;
import com.goalfirst.engine.funding.repository.GoalFundingRepository;
import com.goalfirst.engine.goal.dto.UpdateGoalRequest;
import com.goalfirst.engine.goal.entity.Goal;
import com.goalfirst.engine.goal.enums.DeadlineFlexibility;
import com.goalfirst.engine.goal.enums.GoalPriority;
import com.goalfirst.engine.goal.enums.GoalType;
import com.goalfirst.engine.goal.repository.GoalRepository;
import com.goalfirst.engine.profile.repository.FinancialProfileRepository;
import com.goalfirst.engine.user.entity.AppUser;
import com.goalfirst.engine.user.repository.AppUserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GoalUpdateServiceTest {

    @Mock
    private AppUserRepository appUserRepository;

    @Mock
    private GoalRepository goalRepository;

    @Mock
    private GoalFundingRepository goalFundingRepository;

    @Mock
    private FinancialProfileRepository financialProfileRepository;

    @Mock
    private AppUser user;

    @Mock
    private Goal goal;

    @Mock
    private GoalFunding funding;

    @Test
    void updatesExistingGoalAndFundingWithoutReplacingTheirAssociations() {
        UUID userId = UUID.randomUUID();
        UUID goalId = UUID.randomUUID();
        when(appUserRepository.findById(userId)).thenReturn(Optional.of(user));
        when(goalRepository.findByIdAndUser_Id(goalId, userId)).thenReturn(Optional.of(goal));
        when(goalFundingRepository.findByGoal_Id(goalId)).thenReturn(Optional.of(funding));
        when(goalRepository.save(goal)).thenReturn(goal);
        when(goalFundingRepository.save(funding)).thenReturn(funding);
        when(goal.getId()).thenReturn(goalId);
        when(goal.getUser()).thenReturn(user);
        when(user.getId()).thenReturn(userId);
        when(goal.getTitle()).thenReturn("Updated Bike");
        when(goal.getGoalType()).thenReturn(GoalType.VEHICLE);
        when(goal.getCurrentCost()).thenReturn(new BigDecimal("125000"));
        when(goal.getTargetDate()).thenReturn(LocalDate.now().plusMonths(24));
        when(goal.getDeadlineFlexibility()).thenReturn(DeadlineFlexibility.FLEXIBLE);
        when(goal.getPriority()).thenReturn(GoalPriority.HIGH);
        when(funding.getExistingSavings()).thenReturn(new BigDecimal("45000"));
        when(funding.getPlannedMonthlyContribution()).thenReturn(new BigDecimal("3500"));
        GoalService service = new GoalService(
                appUserRepository,
                goalRepository,
                goalFundingRepository,
                financialProfileRepository);
        UpdateGoalRequest request = new UpdateGoalRequest(
                "Updated Bike",
                GoalType.VEHICLE,
                new BigDecimal("125000"),
                LocalDate.now().plusMonths(24),
                true,
                GoalPriority.HIGH,
                new GoalFundingRequest(new BigDecimal("45000"), new BigDecimal("3500")));

        var response = service.updateGoal(userId, goalId, request);

        verify(goal).updateGoalDetails(
                "Updated Bike",
                GoalType.VEHICLE,
                new BigDecimal("125000"),
                request.deadlineDate(),
                DeadlineFlexibility.FLEXIBLE,
                GoalPriority.HIGH);
        verify(funding).updateFundingDetails(new BigDecimal("45000"), new BigDecimal("3500"));
        verify(goalRepository).save(goal);
        verify(goalFundingRepository).save(funding);
        assertEquals(goalId, response.goalId());
        assertEquals(userId, response.userId());
        assertEquals(new BigDecimal("45000"), response.goalFunding().existingSavings());
    }

    @Test
    void doesNotUpdateGoalOwnedByAnotherUser() {
        UUID userId = UUID.randomUUID();
        UUID goalId = UUID.randomUUID();
        when(appUserRepository.findById(userId)).thenReturn(Optional.of(user));
        when(goalRepository.findByIdAndUser_Id(goalId, userId)).thenReturn(Optional.empty());
        GoalService service = new GoalService(
                appUserRepository,
                goalRepository,
                goalFundingRepository,
                financialProfileRepository);

        org.junit.jupiter.api.Assertions.assertThrows(
                ResourceNotFoundException.class,
                () -> service.updateGoal(userId, goalId, new UpdateGoalRequest(
                        "Bike",
                        GoalType.VEHICLE,
                        new BigDecimal("120000"),
                        LocalDate.now().plusMonths(24),
                        false,
                        GoalPriority.HIGH,
                        new GoalFundingRequest(BigDecimal.ZERO, BigDecimal.ZERO))));

        verify(goalFundingRepository, never()).findByGoal_Id(goalId);
        verify(goalRepository, never()).save(goal);
        verify(goalFundingRepository, never()).save(funding);
    }
}
