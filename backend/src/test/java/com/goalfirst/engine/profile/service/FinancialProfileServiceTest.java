package com.goalfirst.engine.profile.service;

import com.goalfirst.engine.common.exception.ResourceNotFoundException;
import com.goalfirst.engine.profile.dto.FinancialProfileRequest;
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
class FinancialProfileServiceTest {

    @Mock
    private AppUserRepository appUserRepository;

    @Mock
    private FinancialProfileRepository financialProfileRepository;

    @Test
    void createsProfileAndPreservesUnprovidedValuesAsNull() {
        UUID userId = UUID.randomUUID();
        AppUser user = new AppUser("Aarav", "aarav@example.test", 23);
        when(appUserRepository.findById(userId)).thenReturn(Optional.of(user));
        when(financialProfileRepository.findByUser_Id(userId)).thenReturn(Optional.empty());
        when(financialProfileRepository.save(any(FinancialProfile.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        FinancialProfileService service = new FinancialProfileService(
                appUserRepository, financialProfileRepository);

        var response = service.upsertProfile(userId, request(new BigDecimal("35000")));

        ArgumentCaptor<FinancialProfile> savedProfile = ArgumentCaptor.forClass(FinancialProfile.class);
        verify(financialProfileRepository).save(savedProfile.capture());
        assertSame(user, savedProfile.getValue().getUser());
        assertEquals(new BigDecimal("35000"), response.monthlyNetIncome());
        assertNull(response.essentialExpenses());
        assertNull(response.emergencyFundAmount());
        assertNull(response.otherCommitments());
    }

    @Test
    void updatesExistingProfileInsteadOfCreatingAnother() {
        UUID userId = UUID.randomUUID();
        AppUser user = new AppUser("Aarav", "aarav@example.test", 23);
        FinancialProfile existing = new FinancialProfile(
                user,
                new BigDecimal("30000"),
                IncomeStability.STABLE,
                new BigDecimal("10000"),
                null,
                null,
                null,
                new BigDecimal("5000"),
                RiskPreference.MODERATE);
        when(appUserRepository.findById(userId)).thenReturn(Optional.of(user));
        when(financialProfileRepository.findByUser_Id(userId)).thenReturn(Optional.of(existing));
        when(financialProfileRepository.save(existing)).thenReturn(existing);
        FinancialProfileService service = new FinancialProfileService(
                appUserRepository, financialProfileRepository);

        var response = service.upsertProfile(userId, request(new BigDecimal("35000")));

        verify(financialProfileRepository).save(existing);
        assertEquals(new BigDecimal("35000"), response.monthlyNetIncome());
        assertNull(response.essentialExpenses());
        assertNull(response.emergencyFundAmount());
    }

    @Test
    void rejectsUnknownUser() {
        UUID userId = UUID.randomUUID();
        when(appUserRepository.findById(userId)).thenReturn(Optional.empty());
        FinancialProfileService service = new FinancialProfileService(
                appUserRepository, financialProfileRepository);

        assertThrows(ResourceNotFoundException.class,
                () -> service.upsertProfile(userId, request(new BigDecimal("35000"))));
    }

    @Test
    void retrievesExistingProfileWithoutReplacingUnknownValues() {
        UUID userId = UUID.randomUUID();
        AppUser user = org.mockito.Mockito.mock(AppUser.class);
        when(user.getId()).thenReturn(userId);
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
        when(appUserRepository.findById(userId)).thenReturn(Optional.of(user));
        when(financialProfileRepository.findByUser_Id(userId)).thenReturn(Optional.of(profile));

        var response = new FinancialProfileService(appUserRepository, financialProfileRepository)
                .getFinancialProfile(userId);

        assertEquals(userId, response.userId());
        assertEquals(new BigDecimal("35000"), response.monthlyNetIncome());
        assertNull(response.essentialExpenses());
        assertNull(response.emergencyFundAmount());
    }

    @Test
    void retrievalReturnsNotFoundForUnknownUser() {
        UUID userId = UUID.randomUUID();
        when(appUserRepository.findById(userId)).thenReturn(Optional.empty());
        FinancialProfileService service = new FinancialProfileService(
                appUserRepository, financialProfileRepository);
        assertThrows(ResourceNotFoundException.class, () -> service.getFinancialProfile(userId));
    }

    @Test
    void retrievalReturnsNotFoundForMissingProfile() {
        UUID userId = UUID.randomUUID();
        when(appUserRepository.findById(userId)).thenReturn(Optional.of(
                new AppUser("Aarav", "aarav@example.test", 23)));
        when(financialProfileRepository.findByUser_Id(userId)).thenReturn(Optional.empty());
        FinancialProfileService service = new FinancialProfileService(
                appUserRepository, financialProfileRepository);
        assertThrows(ResourceNotFoundException.class, () -> service.getFinancialProfile(userId));
    }

    private FinancialProfileRequest request(BigDecimal income) {
        return new FinancialProfileRequest(
                income,
                IncomeStability.UNKNOWN,
                null,
                null,
                null,
                null,
                null,
                RiskPreference.NOT_PROVIDED);
    }
}
