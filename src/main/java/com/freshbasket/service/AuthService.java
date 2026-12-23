package com.freshbasket.service;

import com.freshbasket.dto.*;
import com.freshbasket.exception.ApiException;
import com.freshbasket.model.*;
import com.freshbasket.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.util.Locale;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordHasher hasher;

    public AuthService(UserRepository users, PasswordHasher hasher) {
        this.users = users;
        this.hasher = hasher;
    }

    public UserView register(RegisterRequest request) {
        String email = normalise(request.email());
        if (users.existsById(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "This email already has an account");
        }
        User user = new User(email, request.name().trim(), hasher.hash(request.password()));
        return view(users.save(user));
    }

    public UserView login(LoginRequest request) {
        return users.findById(normalise(request.email()))
                .filter(user -> hasher.matches(request.password(), user.getPasswordHash()))
                .map(AuthService::view)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Email or password is wrong"));
    }

    public UserView find(String email) {
        return email == null ? null : users.findById(email).map(AuthService::view).orElse(null);
    }

    private static String normalise(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private static UserView view(User user) {
        return new UserView(user.getName(), user.getEmail(), user.getRole().name());
    }
}
