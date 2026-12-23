package com.freshbasket.controller;

import com.freshbasket.dto.*;
import com.freshbasket.service.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import com.freshbasket.model.CustomerOrder;
import jakarta.servlet.http.HttpSession;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orders;

    public OrderController(OrderService orders) {
        this.orders = orders;
    }

    @GetMapping
    List<CustomerOrder> history(HttpSession session) {
        return orders.history(Sessions.requireEmail(session));
    }

    @PostMapping
    CustomerOrder place(@Valid @RequestBody OrderRequest body, HttpSession session) {
        return orders.place(Sessions.requireEmail(session), body);
    }
}
