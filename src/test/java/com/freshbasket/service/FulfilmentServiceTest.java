package com.freshbasket.service;

import com.freshbasket.exception.ApiException;
import com.freshbasket.model.*;
import com.freshbasket.repository.*;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FulfilmentServiceTest {

    private final CustomerOrderRepository orders =
            mock(CustomerOrderRepository.class);
    private final UserRepository users =
            mock(UserRepository.class);
    private final NotificationService notifications =
            mock(NotificationService.class);

    private final FulfilmentService service =
            new FulfilmentService(orders, users, notifications);

    private CustomerOrder order() {
        return new CustomerOrder(
                "customer@test.com", "Address", "item", 100, "today");
    }

    private User courier() {
        User u = new User("courier@test.com", "Courier", "hash");
        u.setRole(Role.DELIVERY);
        return u;
    }

    @Test
    void assignsPlacedOrderToDeliveryUser() {
        CustomerOrder o = order();

        when(orders.findById(1L)).thenReturn(Optional.of(o));
        when(users.findById("courier@test.com"))
                .thenReturn(Optional.of(courier()));

        CustomerOrder result = service.assign(1L, "courier@test.com");

        assertEquals("ASSIGNED", result.getStatus());
        assertEquals("courier@test.com", result.getCourier());

        verify(notifications, times(2)).send(anyString(), anyString());
        verify(notifications).sendToRole(eq(Role.ADMIN), anyString());
    }

    @Test
    void rejectsAssignmentToNonDeliveryUser() {
        CustomerOrder o = order();
        User u = new User("user@test.com", "User", "hash");

        when(orders.findById(1L)).thenReturn(Optional.of(o));
        when(users.findById("user@test.com"))
                .thenReturn(Optional.of(u));

        ApiException ex = assertThrows(
                ApiException.class,
                () -> service.assign(1L, "user@test.com"));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertEquals("PLACED", o.getStatus());
    }

    @Test
    void advancesAssignedOrderThroughDeliveryStages() {
        CustomerOrder o = order();
        o.setCourier("courier@test.com");
        o.setStatus("ASSIGNED");

        when(orders.findById(1L)).thenReturn(Optional.of(o));

        assertEquals(
                "OUT_FOR_DELIVERY",
                service.advance(1L, "courier@test.com").getStatus());

        assertEquals(
                "DELIVERED",
                service.advance(1L, "courier@test.com").getStatus());

        verify(notifications, times(2))
                .send(eq("customer@test.com"), anyString());
    }

    @Test
    void rejectsAdvanceByDifferentCourier() {
        CustomerOrder o = order();
        o.setCourier("courier@test.com");
        o.setStatus("ASSIGNED");

        when(orders.findById(1L)).thenReturn(Optional.of(o));

        ApiException ex = assertThrows(
                ApiException.class,
                () -> service.advance(1L, "other@test.com"));

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatus());
        assertEquals("ASSIGNED", o.getStatus());
    }

    @Test
    void rejectsMissingOrder() {
        when(orders.findById(99L)).thenReturn(Optional.empty());

        ApiException ex = assertThrows(
                ApiException.class,
                () -> service.advance(99L, "courier@test.com"));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }
}