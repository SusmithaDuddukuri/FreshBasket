package com.freshbasket.controller;

import com.freshbasket.dto.UserView;
import com.freshbasket.exception.ApiException;
import jakarta.servlet.http.*;
import org.springframework.http.HttpStatus;

/** Session helpers shared by the controllers. */
final class Sessions {
    static final String EMAIL = "email";

    private Sessions() {
    }

    static UserView start(HttpServletRequest request, UserView user) {
        request.getSession(true);
        request.changeSessionId();
        request.getSession().setAttribute(EMAIL, user.email());
        return user;
    }

    static String requireEmail(HttpSession session) {
        if (session.getAttribute(EMAIL) instanceof String email) {
            return email;
        }
        throw new ApiException(HttpStatus.UNAUTHORIZED, "Please sign in first");
    }
}
