package com.freshbasket.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.freshbasket.dto.*;
import com.freshbasket.exception.ApiException;
import com.freshbasket.model.*;
import com.freshbasket.repository.*;
import java.util.*;
import org.junit.jupiter.api.Test;

class OrderServiceTest {
    private final ProductRepository products = mock(ProductRepository.class);
    private final CustomerOrderRepository orders = mock(CustomerOrderRepository.class);
    private final OrderService service = new OrderService(products, orders, mock(NotificationService.class));
    private final OrderRequest request =
            new OrderRequest("A", "9999999999", "Guntur", List.of(new OrderLine(1L, 3)));

    @Test
    void totalUsesDatabasePrice() {
        Product tomato = new Product(1L, "Tomato", "v", 40, "T", "Guntur");
        when(products.findById(1L)).thenReturn(Optional.of(tomato));
        when(orders.save(any())).thenAnswer(call -> call.getArgument(0));

        assertEquals(120, service.place("a@b.in", request).getTotal());
    }

    @Test
    void unknownProductIsRejected() {
        when(products.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ApiException.class, () -> service.place("a@b.in", request));
    }
}
