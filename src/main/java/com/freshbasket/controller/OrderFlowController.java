package com.freshbasket.controller;

import com.freshbasket.dto.UserView;
import com.freshbasket.model.*;
import com.freshbasket.repository.UserRepository;
import com.freshbasket.service.*;
import jakarta.servlet.http.HttpSession;
import java.util.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class OrderFlowController {
    private final AccessService access;
    private final FulfilmentService fulfilment;
    private final NotificationService notifications;
    private final UserRepository users;

    public OrderFlowController(AccessService access, FulfilmentService fulfilment,
            NotificationService notifications, UserRepository users) {
        this.access = access;
        this.fulfilment = fulfilment;
        this.notifications = notifications;
        this.users = users;
    }

    @GetMapping("/notifications")
    List<Notification> notifications(HttpSession session) {
        return notifications.latest(Sessions.requireEmail(session));
    }

    @PostMapping("/notifications/read")
    Map<String, String> markRead(HttpSession session) {
        notifications.markSeen(Sessions.requireEmail(session));
        return Map.of();
    }

    @GetMapping("/seller/orders")
    List<CustomerOrder> sellerOrders(HttpSession session) {
        allow(session, Role.SELLER, Role.ADMIN);
        return fulfilment.all();
    }

    @GetMapping("/seller/couriers")
    List<UserView> couriers(HttpSession session) {
        allow(session, Role.SELLER, Role.ADMIN);
        return users.findByRole(Role.DELIVERY).stream()
                .map(u -> new UserView(u.getName(), u.getEmail(), u.getRole().name()))
                .toList();
    }

    @PostMapping("/seller/orders/{id}")
    CustomerOrder assign(@PathVariable Long id, @RequestBody Map<String, String> body, HttpSession session) {
        allow(session, Role.SELLER, Role.ADMIN);
        return fulfilment.assign(id, body.getOrDefault("courier", ""));
    }

    @GetMapping("/delivery/orders")
    List<CustomerOrder> deliveries(HttpSession session) {
        return fulfilment.assignedTo(allow(session, Role.DELIVERY));
    }

    @PostMapping("/delivery/orders/{id}")
    CustomerOrder advance(@PathVariable Long id, HttpSession session) {
        return fulfilment.advance(id, allow(session, Role.DELIVERY));
    }

    private String allow(HttpSession session, Role... roles) {
        String email = Sessions.requireEmail(session);
        access.require(email, roles);
        return email;
    }
}
