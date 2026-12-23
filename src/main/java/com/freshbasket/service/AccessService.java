package com.freshbasket.service;

import com.freshbasket.exception.ApiException;
import com.freshbasket.model.Role;
import com.freshbasket.repository.UserRepository;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/** Checks the role stored in the database, so a role change applies immediately. */
@Service
public class AccessService {
    private final UserRepository users;

    public AccessService(UserRepository users) {
        this.users = users;
    }

    public void require(String email, Role... allowed) {
        boolean permitted = users.findById(email)
                .map(user -> Set.of(allowed).contains(user.getRole()))
                .orElse(false);
        if (!permitted) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Your account cannot do this");
        }
    }
}
