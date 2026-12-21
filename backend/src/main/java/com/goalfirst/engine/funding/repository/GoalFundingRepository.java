package com.goalfirst.engine.funding.repository;

import com.goalfirst.engine.funding.entity.GoalFunding;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GoalFundingRepository extends JpaRepository<GoalFunding, UUID> {

    Optional<GoalFunding> findByGoal_Id(UUID goalId);

    List<GoalFunding> findAllByGoal_IdIn(Collection<UUID> goalIds);
}
