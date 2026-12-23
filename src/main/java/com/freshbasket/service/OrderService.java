package com.freshbasket.service;

import com.freshbasket.dto.*;
import com.freshbasket.exception.ApiException;
import com.freshbasket.model.*;
import com.freshbasket.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.*;

@Service
public class OrderService {
    private final ProductRepository products;
    private final CustomerOrderRepository orders;

    private final NotificationService notifications;

    public OrderService(ProductRepository products, CustomerOrderRepository orders,
            NotificationService notifications) {
        this.notifications = notifications;
        this.products = products;
        this.orders = orders;
    }

    public List<CustomerOrder> history(String email) {
        return orders.findByEmailOrderByIdDesc(email);
    }

    /** Creates an order. Prices are always read from the database. */
    @org.springframework.transaction.annotation.Transactional
    public CustomerOrder place(String email, OrderRequest request) {
        StringJoiner items = new StringJoiner(", ");
        long total = 0;
        for (OrderLine line : request.lines()) {
            Product product = products.findById(line.id())
                    .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Unknown product"));
            items.add(product.getName() + " x " + line.qty() + " kg");
            total += (long) product.getPrice() * line.qty();
        }
        String address = request.name() + ", " + request.phone() + ", " + request.address();
        CustomerOrder order =
                orders.save(new CustomerOrder(email, address, items.toString(), total, LocalDate.now().toString()));
        String summary = "Order #" + order.getId() + " placed, total ₹" + total;
        notifications.send(email, summary);
        notifications.sendToRole(Role.SELLER, summary + ". Assign a delivery person.");
        notifications.sendToRole(Role.ADMIN, summary);
        return order;
    }
}
