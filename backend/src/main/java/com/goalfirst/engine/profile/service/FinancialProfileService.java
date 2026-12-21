package com.goalfirst.engine.profile.service;

import com.goalfirst.engine.common.exception.ResourceNotFoundException;
import com.goalfirst.engine.profile.dto.FinancialProfileRequest;
import com.goalfirst.engine.profile.dto.FinancialProfileResponse;
import com.goalfirst.engine.profile.entity.FinancialProfile;
import com.goalfirst.engine.profile.repository.FinancialProfileRepository;
import com.goalfirst.engine.user.entity.AppUser;
import com.goalfirst.engine.user.repository.AppUserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class FinancialProfileService {

    private final AppUserRepository appUserRepository;
    private final FinancialProfileRepository financialProfileRepository;

    public FinancialProfileService(
            AppUserRepository appUserRepository,
            FinancialProfileRepository financialProfileRepository) {
        this.appUserRepository = appUserRepository;
        this.financialProfileRepository = financialProfileRepository;
    }

    @Transactional
    public FinancialProfileResponse upsertProfile(UUID userId, FinancialProfileRequest request) {
        AppUser user = appUserRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        FinancialProfile profile = financialProfileRepository.findByUser_Id(userId)
                .map(existing -> {
                    existing.updateFinancialDetails(
                            request.monthlyNetIncome(),
                            request.incomeStability(),
                            request.essentialExpenses(),
                            request.emiTotal(),
                            request.otherCommitments(),
                            request.cashBuffer(),
                            request.emergencyFundAmount(),
                            request.riskPreference());
                    return existing;
                })
                .orElseGet(() -> new FinancialProfile(
                        user,
                        request.monthlyNetIncome(),
                        request.incomeStability(),
                        request.essentialExpenses(),
                        request.emiTotal(),
                        request.otherCommitments(),
                        request.cashBuffer(),
                        request.emergencyFundAmount(),
                        request.riskPreference()));

        return toResponse(financialProfileRepository.save(profile));
    }

    @Transactional(readOnly = true)
    public FinancialProfileResponse getFinancialProfile(UUID userId) {
        appUserRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        FinancialProfile profile = financialProfileRepository.findByUser_Id(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Financial profile not found"));
        return toResponse(profile);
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
