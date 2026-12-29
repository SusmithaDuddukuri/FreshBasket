package com.freshbasket.service;

import com.freshbasket.model.*;
import com.freshbasket.repository.*;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class NotificationServiceTest {

    private final NotificationRepository notifications =
            mock(NotificationRepository.class);
    private final UserRepository users =
            mock(UserRepository.class);

    private final NotificationService service =
            new NotificationService(notifications, users);

    @Test
    void sendsNotificationToRecipient() {
        service.send("customer@test.com", "Order placed");

        verify(notifications).save(argThat(n ->
                n.getMessage().equals("Order placed")));
    }

    @Test
    void sendsNotificationToEveryUserWithRole() {
        User first = new User("one@test.com", "One", "hash");
        User second = new User("two@test.com", "Two", "hash");

        when(users.findByRole(Role.ADMIN))
                .thenReturn(List.of(first, second));

        service.sendToRole(Role.ADMIN, "New order");

        verify(notifications, times(2)).save(any(Notification.class));
    }

    @Test
    void retrievesLatestNotificationsForRecipient() {
        List<Notification> expected = List.of(
                new Notification("customer@test.com", "Order placed"));

        when(notifications.findTop20ByRecipientOrderByIdDesc(
                "customer@test.com")).thenReturn(expected);

        List<Notification> result =
                service.latest("customer@test.com");

        assertEquals(1, result.size());
        assertEquals("Order placed", result.get(0).getMessage());
    }

    @Test
    void marksLatestNotificationsAsSeen() {
        Notification notification =
                new Notification("customer@test.com", "Order placed");

        when(notifications.findTop20ByRecipientOrderByIdDesc(
                "customer@test.com")).thenReturn(List.of(notification));

        service.markSeen("customer@test.com");

        assertTrue(notification.isSeen());
    }
}