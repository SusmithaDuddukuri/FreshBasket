package com.freshbasket.controller;

import com.freshbasket.dto.*;
import com.freshbasket.exception.ApiException;
import com.freshbasket.model.*;
import com.freshbasket.repository.*;
import com.freshbasket.service.AccessService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class DashboardController {
    private final AccessService access;
    private final UserRepository users;
    private final ProductRepository products;
    private final CustomerOrderRepository orders;

    public DashboardController(AccessService access, UserRepository users, ProductRepository products,
            CustomerOrderRepository orders) {
        this.access = access;
        this.users = users;
        this.products = products;
        this.orders = orders;
    }

    @GetMapping("/admin/summary")
    Map<String, Object> summary(HttpSession session) {
        allow(session, Role.ADMIN);
        long revenue = orders.findAll().stream().mapToLong(CustomerOrder::getTotal).sum();
        List<UserView> people = users.findAll().stream()
                .map(u -> new UserView(u.getName(), u.getEmail(), u.getRole().name()))
                .toList();
        return Map.of("orders", orders.count(), "revenue", revenue, "products", products.count(), "users", people);
    }

    @PostMapping("/admin/role")
    Map<String, String> changeRole(@Valid @RequestBody RoleRequest body, HttpSession session) {
        String admin = allow(session, Role.ADMIN);
        if (admin.equals(body.email())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "You cannot change your own role");
        }
        User user = users.findById(body.email())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
        user.setRole(body.role());
        users.save(user);
        return Map.of();
    }

    @PostMapping("/seller/products/{id}")
    Product changePrice(@PathVariable Long id, @Valid @RequestBody PriceRequest body, HttpSession session) {
        allow(session, Role.SELLER, Role.ADMIN);
        Product product = products.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found"));
        product.setPrice(body.price());
        return products.save(product);
    }

    private String allow(HttpSession session, Role... roles) {
        String email = Sessions.requireEmail(session);
        access.require(email, roles);
        return email;
    }
}
