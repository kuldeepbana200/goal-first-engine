package com.goalfirst.engine;

import com.goalfirst.engine.funding.entity.GoalFunding;
import com.goalfirst.engine.funding.repository.GoalFundingRepository;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

@DataJpaTest(showSql = false)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class CoreDomainPersistenceTest {

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private FinancialProfileRepository financialProfileRepository;

    @Autowired
    private GoalRepository goalRepository;

    @Autowired
    private GoalFundingRepository goalFundingRepository;

    @Test
    void savesAndRetrievesUserProfileGoalAndFunding() {
        String uniqueEmail = "phase2-" + UUID.randomUUID() + "@example.com";

        AppUser user = appUserRepository.saveAndFlush(
                new AppUser("Persistence Test User", uniqueEmail));

        FinancialProfile profile = financialProfileRepository.saveAndFlush(
                new FinancialProfile(
                        user,
                        new BigDecimal("35000.00"),
                        IncomeStability.STABLE,
                        null, // Unknown expenses remain unknown; they are not treated as zero.
                        null,
                        null,
                        null,
                        null, // Emergency-fund amount has not yet been supplied.
                        RiskPreference.NOT_PROVIDED));

        Goal goal = goalRepository.saveAndFlush(
                new Goal(
                        user,
                        "Bike",
                        GoalType.VEHICLE,
                        new BigDecimal("120000.00"),
                        LocalDate.now().plusMonths(24),
                        DeadlineFlexibility.FIXED,
                        GoalPriority.HIGH));

        GoalFunding funding = goalFundingRepository.saveAndFlush(
                new GoalFunding(
                        goal,
                        new BigDecimal("40000.00"),
                        new BigDecimal("3000.00")));

        AppUser savedUser = appUserRepository.findByEmailIgnoreCase(uniqueEmail).orElseThrow();
        FinancialProfile savedProfile = financialProfileRepository.findByUser_Id(savedUser.getId()).orElseThrow();
        Goal savedGoal = goalRepository.findAllByUser_IdOrderByCreatedAtDesc(savedUser.getId())
                .stream()
                .filter(item -> item.getId().equals(goal.getId()))
                .findFirst()
                .orElseThrow();
        GoalFunding savedFunding = goalFundingRepository.findByGoal_Id(savedGoal.getId()).orElseThrow();

        assertNotNull(savedUser.getId());
        assertEquals("Persistence Test User", savedUser.getName());
        assertEquals(new BigDecimal("35000.00"), savedProfile.getMonthlyNetIncome());
        assertNull(savedProfile.getEssentialExpenses());
        assertEquals(RiskPreference.NOT_PROVIDED, savedProfile.getRiskPreference());
        assertEquals(new BigDecimal("120000.00"), savedGoal.getCurrentCost());
        assertEquals(new BigDecimal("40000.00"), savedFunding.getExistingSavings());
        assertEquals(new BigDecimal("3000.00"), savedFunding.getPlannedMonthlyContribution());
    }
}
