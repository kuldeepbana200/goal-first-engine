package com.goalfirst.engine.profile.controller;

import com.goalfirst.engine.profile.dto.FinancialProfileRequest;
import com.goalfirst.engine.profile.dto.FinancialProfileResponse;
import com.goalfirst.engine.profile.service.FinancialProfileService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users/{userId}/financial-profile")
public class ProfileController {

    private final FinancialProfileService financialProfileService;

    public ProfileController(FinancialProfileService financialProfileService) {
        this.financialProfileService = financialProfileService;
    }

    @PutMapping
    public ResponseEntity<FinancialProfileResponse> upsertProfile(
            @PathVariable UUID userId,
            @Valid @RequestBody FinancialProfileRequest request) {
        return ResponseEntity.ok(financialProfileService.upsertProfile(userId, request));
    }

    @GetMapping
    public ResponseEntity<FinancialProfileResponse> getFinancialProfile(@PathVariable UUID userId) {
        return ResponseEntity.ok(financialProfileService.getFinancialProfile(userId));
    }
}
