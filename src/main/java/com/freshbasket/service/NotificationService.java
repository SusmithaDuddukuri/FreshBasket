package com.freshbasket.service;

import com.freshbasket.model.*;
import com.freshbasket.repository.*;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationService {
    private final NotificationRepository notifications;
    private final UserRepository users;

    public NotificationService(NotificationRepository notifications, UserRepository users) {
        this.notifications = notifications;
        this.users = users;
    }

    public void send(String recipient, String message) {
        notifications.save(new Notification(recipient, message));
    }

    public void sendToRole(Role role, String message) {
        users.findByRole(role).forEach(user -> send(user.getEmail(), message));
    }

    public List<Notification> latest(String recipient) {
        return notifications.findTop20ByRecipientOrderByIdDesc(recipient);
    }

    @Transactional
    public void markSeen(String recipient) {
        latest(recipient).forEach(Notification::markSeen);
    }
}
