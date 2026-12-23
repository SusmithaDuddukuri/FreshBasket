package com.freshbasket.service;

import com.freshbasket.exception.ApiException;
import com.freshbasket.model.*;
import com.freshbasket.repository.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Moves an order: PLACED, ASSIGNED, OUT_FOR_DELIVERY, DELIVERED. */
@Service
public class FulfilmentService {
    private final CustomerOrderRepository orders;
    private final UserRepository users;
    private final NotificationService notifications;

    public FulfilmentService(CustomerOrderRepository orders, UserRepository users,
            NotificationService notifications) {
        this.orders = orders;
        this.users = users;
        this.notifications = notifications;
    }

    public List<CustomerOrder> all() {
        return orders.findAll();
    }

    public List<CustomerOrder> assignedTo(String courier) {
        return orders.findAll().stream().filter(o -> courier.equals(o.getCourier())).toList();
    }

    @Transactional
    public CustomerOrder assign(Long id, String courier) {
        CustomerOrder order = find(id);
        boolean isCourier = users.findById(courier).map(u -> u.getRole() == Role.DELIVERY).orElse(false);
        if (!isCourier || !"PLACED".equals(order.getStatus())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "This order cannot be assigned to that person");
        }
        order.setCourier(courier);
        order.setStatus("ASSIGNED");
        notifications.send(courier, "Order #" + id + " is assigned to you");
        notifications.send(order.getEmail(), "Order #" + id + " has a delivery person");
        notifications.sendToRole(Role.ADMIN, "Order #" + id + " assigned to " + courier);
        return order;
    }

    @Transactional
    public CustomerOrder advance(Long id, String email) {
        CustomerOrder order = find(id);
        if (!email.equals(order.getCourier())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "This order is not assigned to you");
        }
        String next = switch (order.getStatus()) {
            case "ASSIGNED" -> "OUT_FOR_DELIVERY";
            case "OUT_FOR_DELIVERY" -> "DELIVERED";
            default -> throw new ApiException(HttpStatus.BAD_REQUEST, "This order cannot move further");
        };
        order.setStatus(next);
        String message = "Order #" + id + " is now " + next.replace('_', ' ').toLowerCase();
        notifications.send(order.getEmail(), message);
        notifications.sendToRole(Role.SELLER, message);
        notifications.sendToRole(Role.ADMIN, message);
        return order;
    }

    private CustomerOrder find(Long id) {
        return orders.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Order not found"));
    }
}
