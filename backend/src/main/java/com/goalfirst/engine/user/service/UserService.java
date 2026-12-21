package com.goalfirst.engine.user.service;

import com.goalfirst.engine.common.exception.ConflictException;
import com.goalfirst.engine.user.dto.CreateUserRequest;
import com.goalfirst.engine.user.dto.UserResponse;
import com.goalfirst.engine.user.entity.AppUser;
import com.goalfirst.engine.user.repository.AppUserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class UserService {

    private final AppUserRepository appUserRepository;

    public UserService(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);
        if (appUserRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ConflictException("A user with this email already exists");
        }

        AppUser user = appUserRepository.save(
                new AppUser(request.name(), normalizedEmail, request.age()));
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getAge(),
                user.getCreatedAt());
    }
}
