package com.goalfirst.engine;

import com.goalfirst.engine.common.exception.ResourceNotFoundException;
import com.goalfirst.engine.funding.entity.GoalFunding;
import com.goalfirst.engine.funding.repository.GoalFundingRepository;
import com.goalfirst.engine.goal.entity.Goal;
import com.goalfirst.engine.goal.enums.DeadlineFlexibility;
import com.goalfirst.engine.goal.enums.GoalPriority;
import com.goalfirst.engine.goal.enums.GoalType;
import com.goalfirst.engine.goal.repository.GoalRepository;
import com.goalfirst.engine.goal.service.GoalService;
import com.goalfirst.engine.profile.entity.FinancialProfile;
import com.goalfirst.engine.profile.enums.IncomeStability;
import com.goalfirst.engine.profile.enums.RiskPreference;
import com.goalfirst.engine.profile.repository.FinancialProfileRepository;
import com.goalfirst.engine.user.entity.AppUser;
import com.goalfirst.engine.user.repository.AppUserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;

@DataJpaTest(showSql = false)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(GoalService.class)
class GoalDeletionPersistenceTest {

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private FinancialProfileRepository financialProfileRepository;

    @MockitoSpyBean
    private GoalRepository goalRepository;

    @MockitoSpyBean
    private GoalFundingRepository goalFundingRepository;

    @Autowired
    private GoalService goalService;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Test
    void deletesOwnedGoalAndFundingButPreservesProfileAndOtherUsersGoals() {
        AppUser owner = createUser("goal-delete-owner");
        AppUser otherUser = createUser("goal-delete-other");
        FinancialProfile profile = financialProfileRepository.saveAndFlush(profileFor(owner));
        Goal deletedGoal = createGoal(owner, "Bike");
        Goal retainedGoal = createGoal(owner, "Laptop");
        Goal otherUsersGoal = createGoal(otherUser, "Travel");
        goalFundingRepository.saveAndFlush(fundingFor(deletedGoal));
        goalFundingRepository.saveAndFlush(fundingFor(retainedGoal));
        goalFundingRepository.saveAndFlush(fundingFor(otherUsersGoal));

        assertThrows(ResourceNotFoundException.class,
                () -> goalService.deleteGoal(otherUser.getId(), deletedGoal.getId()));
        assertTrue(goalRepository.existsById(deletedGoal.getId()));
        assertTrue(goalFundingRepository.findByGoal_Id(deletedGoal.getId()).isPresent());
        goalService.deleteGoal(owner.getId(), deletedGoal.getId());
        goalRepository.flush();
        goalFundingRepository.flush();

        assertFalse(goalRepository.existsById(deletedGoal.getId()));
        assertTrue(goalFundingRepository.findByGoal_Id(deletedGoal.getId()).isEmpty());
        assertTrue(goalRepository.existsById(retainedGoal.getId()));
        assertTrue(goalRepository.existsById(otherUsersGoal.getId()));
        assertTrue(financialProfileRepository.existsById(profile.getId()));
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void rollsBackWhenEitherDeleteOperationFails() {
        TransactionTemplate transactions = new TransactionTemplate(transactionManager);
        transactions.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);
        Fixture goalDeleteFixture = transactions.execute(status -> createFixture());

        doThrow(new IllegalStateException("Goal deletion failed"))
                .when(goalRepository).delete(any(Goal.class));
        assertThrows(IllegalStateException.class, () -> transactions.executeWithoutResult(status ->
                goalService.deleteGoal(goalDeleteFixture.userId(), goalDeleteFixture.goalId())));
        reset(goalRepository);
        transactions.executeWithoutResult(status -> assertFixtureStillExists(goalDeleteFixture));

        Fixture fundingDeleteFixture = transactions.execute(status -> createFixture());
        doThrow(new IllegalStateException("Funding deletion failed"))
                .when(goalFundingRepository).delete(any(GoalFunding.class));
        assertThrows(IllegalStateException.class, () -> transactions.executeWithoutResult(status ->
                goalService.deleteGoal(fundingDeleteFixture.userId(), fundingDeleteFixture.goalId())));
        verify(goalRepository, never()).delete(any(Goal.class));
        reset(goalFundingRepository);
        transactions.executeWithoutResult(status -> assertFixtureStillExists(fundingDeleteFixture));
    }

    private Fixture createFixture() {
        AppUser user = appUserRepository.saveAndFlush(createUser("goal-delete-rollback"));
        Goal goal = goalRepository.saveAndFlush(createGoal(user, "Rollback Goal"));
        goalFundingRepository.saveAndFlush(fundingFor(goal));
        return new Fixture(user.getId(), goal.getId());
    }

    private void assertFixtureStillExists(Fixture fixture) {
        assertTrue(goalRepository.existsById(fixture.goalId()));
        assertTrue(goalFundingRepository.findByGoal_Id(fixture.goalId()).isPresent());
    }

    private AppUser createUser(String prefix) {
        return appUserRepository.saveAndFlush(
                new AppUser("Goal Delete Test", prefix + "-" + UUID.randomUUID() + "@example.test"));
    }

    private Goal createGoal(AppUser user, String title) {
        return goalRepository.saveAndFlush(new Goal(
                user,
                title,
                GoalType.OTHER,
                new BigDecimal("1000"),
                LocalDate.of(2030, 1, 1),
                DeadlineFlexibility.FIXED,
                GoalPriority.MEDIUM));
    }

    private GoalFunding fundingFor(Goal goal) {
        return new GoalFunding(goal, new BigDecimal("100"), new BigDecimal("50"));
    }

    private FinancialProfile profileFor(AppUser user) {
        return new FinancialProfile(
                user,
                new BigDecimal("50000"),
                IncomeStability.STABLE,
                null,
                null,
                null,
                null,
                null,
                RiskPreference.NOT_PROVIDED);
    }

    private record Fixture(UUID userId, UUID goalId) {
    }
}
