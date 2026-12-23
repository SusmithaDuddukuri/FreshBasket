package com.freshbasket.repository;

import com.freshbasket.model.Notification;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findTop20ByRecipientOrderByIdDesc(String recipient);
}
