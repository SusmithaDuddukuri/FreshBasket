package com.freshbasket.controller;

import com.freshbasket.dto.*;
import com.freshbasket.service.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.*;
import java.util.*;

@RestController
@RequestMapping("/api")
public class AuthController {
    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    @GetMapping("/me")
    Map<String, Object> me(HttpSession session) {
        return Collections.singletonMap("user", auth.find((String) session.getAttribute(Sessions.EMAIL)));
    }

    @PostMapping("/register")
    UserView register(@Valid @RequestBody RegisterRequest body, HttpServletRequest request) {
        return Sessions.start(request, auth.register(body));
    }

    @PostMapping("/login")
    UserView login(@Valid @RequestBody LoginRequest body, HttpServletRequest request) {
        return Sessions.start(request, auth.login(body));
    }

    @PostMapping("/logout")
    Map<String, String> logout(HttpSession session) {
        session.invalidate();
        return Map.of();
    }
}
