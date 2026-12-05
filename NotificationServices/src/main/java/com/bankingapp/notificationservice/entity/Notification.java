package com.bankingapp.notificationservice.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "notification", indexes = {
        @Index(name = "idx_notification_user_id", columnList = "user_id")
})
public class Notification {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(nullable = false, length = 50)
    private String type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private NotificationChannel channel;

    @Column(nullable = false, length = 255)
    private String subject;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String body;

    @Column(nullable = false)
    private boolean read = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Notification() {}

    private Notification(Builder builder) {
        this.userId = builder.userId;
        this.type = builder.type;
        this.channel = builder.channel;
        this.subject = builder.subject;
        this.body = builder.body;
    }

    @PrePersist
    void onCreate() { this.createdAt = Instant.now(); }

    public static Builder builder() { return new Builder(); }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public String getType() { return type; }
    public NotificationChannel getChannel() { return channel; }
    public String getSubject() { return subject; }
    public String getBody() { return body; }
    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }
    public Instant getCreatedAt() { return createdAt; }

    public static class Builder {
        private UUID userId;
        private String type;
        private NotificationChannel channel;
        private String subject;
        private String body;

        public Builder userId(UUID userId) { this.userId = userId; return this; }
        public Builder type(String type) { this.type = type; return this; }
        public Builder channel(NotificationChannel channel) { this.channel = channel; return this; }
        public Builder subject(String subject) { this.subject = subject; return this; }
        public Builder body(String body) { this.body = body; return this; }
        public Notification build() { return new Notification(this); }
    }
}
