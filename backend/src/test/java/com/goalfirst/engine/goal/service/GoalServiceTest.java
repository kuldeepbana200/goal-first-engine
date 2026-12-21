package com.goalfirst.engine.goal.service;

import com.goalfirst.engine.common.exception.ResourceNotFoundException;
import com.goalfirst.engine.funding.dto.GoalFundingRequest;
import com.goalfirst.engine.funding.entity.GoalFunding;
import com.goalfirst.engine.funding.repository.GoalFundingRepository;
import com.goalfirst.engine.goal.dto.CreateGoalRequest;
import com.goalfirst.engine.goal.entity.Goal;
import com.goalfirst.engine.goal.enums.DeadlineFlexibility;
import com.goalfirst.engine.goal.enums.GoalPriority;
import com.goalfirst.engine.goal.enums.GoalType;
import com.goalfirst.engine.goal.repository.GoalRepository;
import com.goalfirst.engine.profile.entity.FinancialProfile;
import com.goalfirst.engine.profile.enums.IncomeStability;
import com.goalfirst.engine.profile.enums.RiskPreference;
import com.goalfirst.engine.profile.repository.FinancialProfileRepository;
import com.goalfirst.engine.user.entity.AppUser;
import com.goalfirst.engine.user.repository.AppUserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GoalServiceTest {

    @Mock
    private AppUserRepository appUserRepository;

    @Mock
    private GoalRepository goalRepository;

    @Mock
    private GoalFundingRepository goalFundingRepository;

    @Mock
    private FinancialProfileRepository financialProfileRepository;

    @Test
    void savesGoalAndFundingTogetherAndReturnsCompleteInput() {
        UUID userId = UUID.randomUUID();
        AppUser user = new AppUser("Aarav", "aarav@example.test", 23);
        when(appUserRepository.findById(userId)).thenReturn(Optional.of(user));
        when(goalRepository.save(any(Goal.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(goalFundingRepository.save(any(GoalFunding.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(financialProfileRepository.findByUser_Id(userId)).thenReturn(Optional.empty());
        GoalService service = service();

        var response = service.createGoal(userId, request());

        ArgumentCaptor<Goal> savedGoal = ArgumentCaptor.forClass(Goal.class);
        ArgumentCaptor<GoalFunding> savedFunding = ArgumentCaptor.forClass(GoalFunding.class);
        verify(goalRepository).save(savedGoal.capture());
        verify(goalFundingRepository).save(savedFunding.capture());
        assertSame(user, savedGoal.getValue().getUser());
        assertSame(savedGoal.getValue(), savedFunding.getValue().getGoal());
        assertEquals(new BigDecimal("120000"), response.currentCost());
        assertEquals(new BigDecimal("40000"), response.goalFunding().existingSavings());
        assertEquals(new BigDecimal("3000"), response.goalFunding().plannedMonthlyContribution());
        assertNull(response.financialProfile());
    }

    @Test
    void retrievalIncludesProfileAndKeepsUnknownValuesNull() {
        UUID goalId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        AppUser user = org.mockito.Mockito.mock(AppUser.class);
        when(user.getId()).thenReturn(userId);
        Goal goal = new Goal(
                user,
                "Bike",
                GoalType.VEHICLE,
                new BigDecimal("120000"),
                LocalDate.now().plusMonths(24),
                DeadlineFlexibility.FIXED,
                GoalPriority.HIGH);
        GoalFunding funding = new GoalFunding(
                goal,
                new BigDecimal("40000"),
                new BigDecimal("3000"));
        FinancialProfile profile = new FinancialProfile(
                user,
                new BigDecimal("35000"),
                IncomeStability.UNKNOWN,
                null,
                null,
                null,
                null,
                null,
                RiskPreference.NOT_PROVIDED);
        when(goalRepository.findById(goalId)).thenReturn(Optional.of(goal));
        when(goalFundingRepository.findByGoal_Id(goalId)).thenReturn(Optional.of(funding));
        when(financialProfileRepository.findByUser_Id(userId)).thenReturn(Optional.of(profile));

        var response = service().getGoal(goalId);

        assertEquals("Bike", response.title());
        assertEquals(GoalType.VEHICLE, response.goalType());
        assertEquals(new BigDecimal("40000"), response.goalFunding().existingSavings());
        assertEquals(new BigDecimal("35000"), response.financialProfile().monthlyNetIncome());
        assertEquals(IncomeStability.UNKNOWN, response.financialProfile().incomeStability());
        assertNull(response.financialProfile().essentialExpenses());
        assertNull(response.financialProfile().emergencyFundAmount());
    }

    @Test
    void rejectsUnknownUserAndUnknownGoal() {
        UUID userId = UUID.randomUUID();
        UUID goalId = UUID.randomUUID();
        when(appUserRepository.findById(userId)).thenReturn(Optional.empty());
        when(goalRepository.findById(goalId)).thenReturn(Optional.empty());
        GoalService service = service();

        assertThrows(ResourceNotFoundException.class, () -> service.createGoal(userId, request()));
        assertThrows(ResourceNotFoundException.class, () -> service.getGoal(goalId));
    }

    private GoalService service() {
        return new GoalService(
                appUserRepository,
                goalRepository,
                goalFundingRepository,
                financialProfileRepository);
    }

    private CreateGoalRequest request() {
        return new CreateGoalRequest(
                "Bike",
                GoalType.VEHICLE,
                new BigDecimal("120000"),
                LocalDate.now().plusMonths(24),
                false,
                GoalPriority.HIGH,
                new GoalFundingRequest(new BigDecimal("40000"), new BigDecimal("3000")));
    }
}
