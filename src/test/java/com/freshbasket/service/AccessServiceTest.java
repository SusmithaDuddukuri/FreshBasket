
package com.freshbasket.service;

import com.freshbasket.exception.ApiException;
import com.freshbasket.model.Role;
import com.freshbasket.model.User;
import com.freshbasket.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AccessServiceTest {

    private UserRepository users;
    private AccessService service;

    @BeforeEach
    void setUp() {
        users = mock(UserRepository.class);
        service = new AccessService(users);
    }

    @Test
    void shouldAllowUserWithAuthorizedRole() {
        User user = new User("seller@example.com", "Seller", "hash");
        user.setRole(Role.SELLER);

        when(users.findById("seller@example.com"))
                .thenReturn(Optional.of(user));

        assertDoesNotThrow(() ->
                service.require("seller@example.com", Role.SELLER, Role.ADMIN));

        verify(users).findById("seller@example.com");
    }

    @Test
    void shouldRejectUserWithUnauthorizedRole() {
        User user = new User("customer@example.com", "Customer", "hash");
        user.setRole(Role.CUSTOMER);

        when(users.findById("customer@example.com"))
                .thenReturn(Optional.of(user));

        assertThrows(ApiException.class, () ->
                service.require("customer@example.com", Role.ADMIN));

        verify(users).findById("customer@example.com");
    }

    @Test
    void shouldRejectUnknownUser() {
        when(users.findById("missing@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(ApiException.class, () ->
                service.require("missing@example.com", Role.ADMIN));

        verify(users).findById("missing@example.com");
    }

    @Test
    void shouldUseUpdatedRoleOnEachRequest() {
        User user = new User("user@example.com", "User", "hash");
        user.setRole(Role.CUSTOMER);

        when(users.findById("user@example.com"))
                .thenReturn(Optional.of(user));

        assertThrows(ApiException.class, () ->
                service.require("user@example.com", Role.ADMIN));

        user.setRole(Role.ADMIN);

        assertDoesNotThrow(() ->
                service.require("user@example.com", Role.ADMIN));

        verify(users, times(2)).findById("user@example.com");
    }
}
