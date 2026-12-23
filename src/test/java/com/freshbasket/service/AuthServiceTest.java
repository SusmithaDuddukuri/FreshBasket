package com.freshbasket.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.freshbasket.dto.*;
import com.freshbasket.exception.ApiException;
import com.freshbasket.model.*;
import com.freshbasket.repository.*;
import java.util.*;
import org.junit.jupiter.api.Test;

class AuthServiceTest {
    private final UserRepository users = mock(UserRepository.class);
    private final PasswordHasher hasher = new PasswordHasher();
    private final AuthService service = new AuthService(users, hasher);

    @Test
    void duplicateEmailIsRejected() {
        when(users.existsById("a@b.in")).thenReturn(true);

        assertThrows(ApiException.class,
                () -> service.register(new RegisterRequest("A", "A@B.in", "secret1")));
    }

    @Test
    void wrongPasswordIsRejected() {
        User user = new User("a@b.in", "A", hasher.hash("secret1"));
        when(users.findById("a@b.in")).thenReturn(Optional.of(user));

        assertThrows(ApiException.class, () -> service.login(new LoginRequest("a@b.in", "wrong")));
        assertEquals("A", service.login(new LoginRequest("a@b.in", "secret1")).name());
    }
}
