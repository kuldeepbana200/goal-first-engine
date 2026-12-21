package com.goalfirst.engine.goal.service;

import com.goalfirst.engine.common.exception.ResourceNotFoundException;
import com.goalfirst.engine.funding.dto.GoalFundingRequest;
import com.goalfirst.engine.funding.entity.GoalFunding;
import com.goalfirst.engine.funding.repository.GoalFundingRepository;
import com.goalfirst.engine.goal.dto.CreateGoalRequest;
import com.goalfirst.engine.goal.dto.GoalListItemResponse;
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
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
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

    @Test
    void listsMultipleGoalsInRepositoryOrderWithTheirOwnFunding() {
        UUID userId = UUID.randomUUID();
        UUID bikeId = UUID.randomUUID();
        UUID laptopId = UUID.randomUUID();
        UUID travelId = UUID.randomUUID();
        AppUser user = org.mockito.Mockito.mock(AppUser.class);
        Goal bike = persistedGoal(user, bikeId, "Bike", new BigDecimal("120000"));
        Goal laptop = persistedGoal(user, laptopId, "Laptop", new BigDecimal("80000"));
        Goal travel = persistedGoal(user, travelId, "Travel", new BigDecimal("150000"));
        GoalFunding bikeFunding = new GoalFunding(
                bike,
                new BigDecimal("40000"),
                new BigDecimal("3000"));
        GoalFunding laptopFunding = new GoalFunding(
                laptop,
                new BigDecimal("10000"),
                new BigDecimal("2000"));
        GoalFunding travelFunding = new GoalFunding(
                travel,
                new BigDecimal("25000"),
                new BigDecimal("5000"));
        when(appUserRepository.findById(userId)).thenReturn(Optional.of(user));
        when(goalRepository.findAllByUser_IdOrderByCreatedAtDesc(userId))
                .thenReturn(List.of(travel, laptop, bike));
        when(goalFundingRepository.findAllByGoal_IdIn(List.of(travelId, laptopId, bikeId)))
                .thenReturn(List.of(bikeFunding, travelFunding, laptopFunding));

        List<GoalListItemResponse> goals = service().getAllGoalsByUserId(userId);

        assertEquals(3, goals.size());
        assertEquals("Travel", goals.get(0).title());
        assertEquals(new BigDecimal("25000"), goals.get(0).goalFunding().existingSavings());
        assertEquals("Laptop", goals.get(1).title());
        assertEquals(new BigDecimal("10000"), goals.get(1).goalFunding().existingSavings());
        assertEquals("Bike", goals.get(2).title());
        assertEquals(new BigDecimal("40000"), goals.get(2).goalFunding().existingSavings());
        verify(financialProfileRepository, org.mockito.Mockito.never()).findByUser_Id(userId);
    }

    @Test
    void returnsEmptyListWhenUserHasNoGoals() {
        UUID userId = UUID.randomUUID();
        when(appUserRepository.findById(userId)).thenReturn(Optional.of(new AppUser("Aarav", "aarav@example.test", 23)));
        when(goalRepository.findAllByUser_IdOrderByCreatedAtDesc(userId)).thenReturn(List.of());

        assertEquals(List.of(), service().getAllGoalsByUserId(userId));
    }

    @Test
    void rejectsUnknownUserWhenListingGoals() {
        UUID userId = UUID.randomUUID();
        when(appUserRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service().getAllGoalsByUserId(userId));
    }

    @Test
    void deletesOnlyOwnedGoalAndItsFundingWithoutTouchingProfile() {
        UUID userId = UUID.randomUUID();
        UUID goalId = UUID.randomUUID();
        AppUser user = new AppUser("Aarav", "aarav@example.test", 23);
        Goal goal = new Goal(
                user,
                "Bike",
                GoalType.VEHICLE,
                new BigDecimal("120000"),
                LocalDate.now().plusMonths(24),
                DeadlineFlexibility.FIXED,
                GoalPriority.HIGH);
        GoalFunding funding = new GoalFunding(goal, new BigDecimal("40000"), new BigDecimal("3000"));
        when(appUserRepository.findById(userId)).thenReturn(Optional.of(user));
        when(goalRepository.findByIdAndUser_Id(goalId, userId)).thenReturn(Optional.of(goal));
        when(goalFundingRepository.findByGoal_Id(goalId)).thenReturn(Optional.of(funding));

        service().deleteGoal(userId, goalId);

        var deletionOrder = inOrder(goalFundingRepository, goalRepository);
        deletionOrder.verify(goalFundingRepository).delete(funding);
        deletionOrder.verify(goalRepository).delete(goal);
        verify(financialProfileRepository, never()).delete(any(FinancialProfile.class));
        verify(goalRepository).findByIdAndUser_Id(goalId, userId);
    }

    @Test
    void rejectsMissingUserOrUnownedGoalBeforeDeletingRecords() {
        UUID userId = UUID.randomUUID();
        UUID goalId = UUID.randomUUID();
        when(appUserRepository.findById(userId)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service().deleteGoal(userId, goalId));
        verify(goalRepository, never()).findByIdAndUser_Id(goalId, userId);

        when(appUserRepository.findById(userId)).thenReturn(Optional.of(
                new AppUser("Aarav", "aarav@example.test", 23)));
        when(goalRepository.findByIdAndUser_Id(goalId, userId)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service().deleteGoal(userId, goalId));
        verify(goalFundingRepository, never()).delete(any(GoalFunding.class));
        verify(goalRepository, never()).delete(any(Goal.class));
    }

    @Test
    void deletesFundingBeforeGoalAndRunsTransactionally() throws NoSuchMethodException {
        UUID userId = UUID.randomUUID();
        UUID goalId = UUID.randomUUID();
        AppUser user = new AppUser("Aarav", "aarav@example.test", 23);
        Goal goal = new Goal(
                user,
                "Bike",
                GoalType.VEHICLE,
                new BigDecimal("120000"),
                LocalDate.now().plusMonths(24),
                DeadlineFlexibility.FIXED,
                GoalPriority.HIGH);
        GoalFunding funding = new GoalFunding(goal, new BigDecimal("40000"), new BigDecimal("3000"));
        when(appUserRepository.findById(userId)).thenReturn(Optional.of(user));
        when(goalRepository.findByIdAndUser_Id(goalId, userId)).thenReturn(Optional.of(goal));
        when(goalFundingRepository.findByGoal_Id(goalId)).thenReturn(Optional.of(funding));
        org.mockito.Mockito.doThrow(new IllegalStateException("Delete failed"))
                .when(goalRepository).delete(goal);

        assertThrows(IllegalStateException.class, () -> service().deleteGoal(userId, goalId));

        verify(goalFundingRepository).delete(funding);
        assertNotNull(GoalService.class.getMethod("deleteGoal", UUID.class, UUID.class)
                .getAnnotation(Transactional.class));
    }

    private Goal persistedGoal(AppUser user, UUID goalId, String title, BigDecimal cost) {
        Goal goal = new Goal(
                user,
                title,
                GoalType.VEHICLE,
                cost,
                LocalDate.now().plusMonths(24),
                DeadlineFlexibility.FIXED,
                GoalPriority.HIGH);
        Goal persistedGoal = org.mockito.Mockito.spy(goal);
        org.mockito.Mockito.doReturn(goalId).when(persistedGoal).getId();
        return persistedGoal;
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
