package com.freshbasket.repository;

import com.freshbasket.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, String> {
    java.util.List<User> findByRole(com.freshbasket.model.Role role);
}
