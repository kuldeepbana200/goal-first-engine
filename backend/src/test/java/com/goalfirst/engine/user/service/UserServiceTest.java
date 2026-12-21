package com.goalfirst.engine.user.service;

import com.goalfirst.engine.common.exception.ConflictException;
import com.goalfirst.engine.user.dto.CreateUserRequest;
import com.goalfirst.engine.user.entity.AppUser;
import com.goalfirst.engine.user.repository.AppUserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private AppUserRepository appUserRepository;

    @Test
    void createsUserFromRequest() {
        when(appUserRepository.existsByEmailIgnoreCase("aarav@example.test")).thenReturn(false);
        when(appUserRepository.save(any(AppUser.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        UserService service = new UserService(appUserRepository);

        service.createUser(new CreateUserRequest("Aarav", "aarav@example.test", 23));

        ArgumentCaptor<AppUser> savedUser = ArgumentCaptor.forClass(AppUser.class);
        verify(appUserRepository).save(savedUser.capture());
        assertEquals("Aarav", savedUser.getValue().getName());
        assertEquals("aarav@example.test", savedUser.getValue().getEmail());
        assertEquals(23, savedUser.getValue().getAge());
    }

    @Test
    void rejectsDuplicateEmail() {
        when(appUserRepository.existsByEmailIgnoreCase("aarav@example.test")).thenReturn(true);
        UserService service = new UserService(appUserRepository);

        assertThrows(
                ConflictException.class,
                () -> service.createUser(new CreateUserRequest("Aarav", "aarav@example.test", 23)));
    }

    @Test
    void normalizesEmailCaseAndRejectsCaseInsensitiveDuplicate() {
        when(appUserRepository.existsByEmailIgnoreCase("aarav@example.test")).thenReturn(true);
        UserService service = new UserService(appUserRepository);

        assertThrows(
                ConflictException.class,
                () -> service.createUser(new CreateUserRequest("Aarav", "  Aarav@Example.Test  ", 23)));
    }
}
