package com.goalfirst.engine.goal.service;

import com.goalfirst.engine.common.exception.ResourceNotFoundException;
import com.goalfirst.engine.funding.dto.GoalFundingResponse;
import com.goalfirst.engine.funding.entity.GoalFunding;
import com.goalfirst.engine.funding.repository.GoalFundingRepository;
import com.goalfirst.engine.goal.dto.CreateGoalRequest;
import com.goalfirst.engine.goal.dto.GoalListItemResponse;
import com.goalfirst.engine.goal.dto.GoalResponse;
import com.goalfirst.engine.goal.dto.UpdateGoalRequest;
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

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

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

    @Transactional(readOnly = true)
    public List<GoalListItemResponse> getAllGoalsByUserId(UUID userId) {
        appUserRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        List<Goal> goals = goalRepository.findAllByUser_IdOrderByCreatedAtDesc(userId);
        if (goals.isEmpty()) {
            return List.of();
        }

        List<UUID> goalIds = goals.stream().map(Goal::getId).toList();
        Map<UUID, GoalFunding> fundingByGoalId = goalFundingRepository.findAllByGoal_IdIn(goalIds)
                .stream()
                .collect(Collectors.toMap(funding -> funding.getGoal().getId(), Function.identity()));
        return goals.stream()
                .map(goal -> {
                    GoalFunding funding = fundingByGoalId.get(goal.getId());
                    if (funding == null) {
                        throw new ResourceNotFoundException("Funding information not found for goal");
                    }
                    return toListItemResponse(goal, funding);
                })
                .toList();
    }

    @Transactional
    public GoalResponse updateGoal(UUID userId, UUID goalId, UpdateGoalRequest request) {
        appUserRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Goal goal = goalRepository.findByIdAndUser_Id(goalId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Goal not found"));
        GoalFunding funding = goalFundingRepository.findByGoal_Id(goalId)
                .orElseThrow(() -> new ResourceNotFoundException("Funding information not found for goal"));

        goal.updateGoalDetails(
                request.title(),
                request.goalType(),
                request.currentCost(),
                request.deadlineDate(),
                request.deadlineFlexible() ? DeadlineFlexibility.FLEXIBLE : DeadlineFlexibility.FIXED,
                request.priority());
        funding.updateFundingDetails(
                request.goalFunding().existingSavings(),
                request.goalFunding().plannedMonthlyContribution());
        goalRepository.save(goal);
        goalFundingRepository.save(funding);
        FinancialProfileResponse profile = financialProfileRepository.findByUser_Id(userId)
                .map(this::toResponse)
                .orElse(null);

        return toResponse(goal, funding, profile);
    }

    @Transactional
    public void deleteGoal(UUID userId, UUID goalId) {
        appUserRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Goal goal = goalRepository.findByIdAndUser_Id(goalId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Goal not found"));
        GoalFunding funding = goalFundingRepository.findByGoal_Id(goalId)
                .orElseThrow(() -> new ResourceNotFoundException("Funding information not found for goal"));

        goalFundingRepository.delete(funding);
        goalRepository.delete(goal);
    }

    private GoalListItemResponse toListItemResponse(Goal goal, GoalFunding funding) {
        return new GoalListItemResponse(
                goal.getId(),
                goal.getTitle(),
                goal.getGoalType(),
                goal.getCurrentCost(),
                goal.getTargetDate(),
                goal.getDeadlineFlexibility() == DeadlineFlexibility.FLEXIBLE,
                goal.getPriority(),
                new GoalFundingResponse(
                        funding.getExistingSavings(),
                        funding.getPlannedMonthlyContribution()));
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
