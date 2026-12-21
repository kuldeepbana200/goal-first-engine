package com.goalfirst.engine.goal.service;

import com.goalfirst.engine.common.exception.ResourceNotFoundException;
import com.goalfirst.engine.funding.dto.GoalFundingResponse;
import com.goalfirst.engine.funding.entity.GoalFunding;
import com.goalfirst.engine.funding.repository.GoalFundingRepository;
import com.goalfirst.engine.goal.dto.CreateGoalRequest;
import com.goalfirst.engine.goal.dto.GoalResponse;
import com.goalfirst.engine.goal.entity.Goal;
import com.goalfirst.engine.goal.enums.DeadlineFlexibility;
import com.goalfirst.engine.goal.repository.GoalRepository;
import com.goalfirst.engine.profile.dto.FinancialProfileResponse;
import com.goalfirst.engine.profile.entity.FinancialProfile;
import com.goalfirst.engine.profile.repository.FinancialProfileRepository;
import com.goalfirst.engine.user.entity.AppUser;
import com.goalfirst.engine.user.repository.AppUserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class GoalService {

    private final AppUserRepository appUserRepository;
    private final GoalRepository goalRepository;
    private final GoalFundingRepository goalFundingRepository;
    private final FinancialProfileRepository financialProfileRepository;

    public GoalService(
            AppUserRepository appUserRepository,
            GoalRepository goalRepository,
            GoalFundingRepository goalFundingRepository,
            FinancialProfileRepository financialProfileRepository) {
        this.appUserRepository = appUserRepository;
        this.goalRepository = goalRepository;
        this.goalFundingRepository = goalFundingRepository;
        this.financialProfileRepository = financialProfileRepository;
    }

    @Transactional
    public GoalResponse createGoal(UUID userId, CreateGoalRequest request) {
        AppUser user = appUserRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Goal goal = goalRepository.save(new Goal(
                user,
                request.title(),
                request.goalType(),
                request.currentCost(),
                request.deadlineDate(),
                request.deadlineFlexible() ? DeadlineFlexibility.FLEXIBLE : DeadlineFlexibility.FIXED,
                request.priority()));
        GoalFunding funding = goalFundingRepository.save(new GoalFunding(
                goal,
                request.goalFunding().existingSavings(),
                request.goalFunding().plannedMonthlyContribution()));
        FinancialProfileResponse profile = financialProfileRepository.findByUser_Id(userId)
                .map(this::toResponse)
                .orElse(null);

        return toResponse(goal, funding, profile);
    }

    @Transactional(readOnly = true)
    public GoalResponse getGoal(UUID goalId) {
        Goal goal = goalRepository.findById(goalId)
                .orElseThrow(() -> new ResourceNotFoundException("Goal not found"));
        GoalFunding funding = goalFundingRepository.findByGoal_Id(goalId)
                .orElseThrow(() -> new ResourceNotFoundException("Funding information not found for goal"));
        FinancialProfileResponse profile = financialProfileRepository.findByUser_Id(goal.getUser().getId())
                .map(this::toResponse)
                .orElse(null);

        return toResponse(goal, funding, profile);
    }

    private GoalResponse toResponse(
            Goal goal,
            GoalFunding funding,
            FinancialProfileResponse profile) {
        return new GoalResponse(
                goal.getId(),
                goal.getUser().getId(),
                goal.getTitle(),
                goal.getGoalType(),
                goal.getCurrentCost(),
                goal.getTargetDate(),
                goal.getDeadlineFlexibility() == DeadlineFlexibility.FLEXIBLE,
                goal.getPriority(),
                new GoalFundingResponse(
                        funding.getExistingSavings(),
                        funding.getPlannedMonthlyContribution()),
                profile);
    }

    private FinancialProfileResponse toResponse(FinancialProfile profile) {
        return new FinancialProfileResponse(
                profile.getUser().getId(),
                profile.getMonthlyNetIncome(),
                profile.getIncomeStability(),
                profile.getEssentialExpenses(),
                profile.getEmiTotal(),
                profile.getOtherCommitments(),
                profile.getCashBuffer(),
                profile.getEmergencyFundAmount(),
                profile.getRiskPreference());
    }
}
