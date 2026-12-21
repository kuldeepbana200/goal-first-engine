package com.goalfirst.engine.goal.repository;

import com.goalfirst.engine.goal.entity.Goal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GoalRepository extends JpaRepository<Goal, UUID> {

    List<Goal> findAllByUser_IdOrderByCreatedAtDesc(UUID userId);

    Optional<Goal> findByIdAndUser_Id(UUID goalId, UUID userId);
}
