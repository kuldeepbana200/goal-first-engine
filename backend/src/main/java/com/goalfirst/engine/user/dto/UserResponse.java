package com.goalfirst.engine.user.dto;

import java.time.Instant;
import java.util.UUID;

public record UserResponse(
        UUID userId,
        String name,
        String email,
        Integer age,
        Instant createdAt) {
}
