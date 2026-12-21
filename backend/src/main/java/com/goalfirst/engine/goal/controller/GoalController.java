package com.goalfirst.engine.goal.controller;

import com.goalfirst.engine.goal.dto.CreateGoalRequest;
import com.goalfirst.engine.goal.dto.GoalListItemResponse;
import com.goalfirst.engine.goal.dto.GoalResponse;
import com.goalfirst.engine.goal.dto.UpdateGoalRequest;
import com.goalfirst.engine.goal.service.GoalService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class GoalController {

    private final GoalService goalService;

    public GoalController(GoalService goalService) {
        this.goalService = goalService;
    }

    @PostMapping("/users/{userId}/goals")
    public ResponseEntity<GoalResponse> createGoal(
            @PathVariable UUID userId,
            @Valid @RequestBody CreateGoalRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(goalService.createGoal(userId, request));
    }

    @GetMapping("/goals/{goalId}")
    public ResponseEntity<GoalResponse> getGoal(@PathVariable UUID goalId) {
        return ResponseEntity.ok(goalService.getGoal(goalId));
    }

    @GetMapping("/users/{userId}/goals")
    public ResponseEntity<List<GoalListItemResponse>> getGoalsForUser(@PathVariable UUID userId) {
        return ResponseEntity.ok(goalService.getAllGoalsByUserId(userId));
    }

    @PutMapping("/users/{userId}/goals/{goalId}")
    public ResponseEntity<GoalResponse> updateGoal(
            @PathVariable UUID userId,
            @PathVariable UUID goalId,
            @Valid @RequestBody UpdateGoalRequest request) {
        return ResponseEntity.ok(goalService.updateGoal(userId, goalId, request));
    }
}
