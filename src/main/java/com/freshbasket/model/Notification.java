package com.freshbasket.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String recipient;
    private String message;
    private Instant created = Instant.now();
    private boolean seen;

    protected Notification() {
        // required by JPA
    }

    public Notification(String recipient, String message) {
        this.recipient = recipient;
        this.message = message;
    }

    public Long getId() {
        return id;
    }

    public String getMessage() {
        return message;
    }

    public Instant getCreated() {
        return created;
    }

    public boolean isSeen() {
        return seen;
    }

    public void markSeen() {
        this.seen = true;
    }
}
