package com.goalfirst.engine.profile.repository;

import com.goalfirst.engine.profile.entity.FinancialProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface FinancialProfileRepository extends JpaRepository<FinancialProfile, UUID> {

    Optional<FinancialProfile> findByUser_Id(UUID userId);

    boolean existsByUser_Id(UUID userId);
}
