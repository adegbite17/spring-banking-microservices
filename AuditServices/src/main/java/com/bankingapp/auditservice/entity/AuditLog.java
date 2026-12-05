package com.bankingapp.auditservice.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "audit_log", indexes = {
        @Index(name = "idx_audit_log_user_id", columnList = "user_id"),
        @Index(name = "idx_audit_log_event_type", columnList = "event_type"),
        @Index(name = "idx_audit_log_created_at", columnList = "created_at")
})
public class AuditLog {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "event_type", nullable = false, length = 50)
    private String eventType;

    @Column(nullable = false, length = 20)
    private String source;

    @Column(name = "user_id")
    private UUID userId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected AuditLog() {}

    private AuditLog(Builder builder) {
        this.eventType = builder.eventType;
        this.source = builder.source;
        this.userId = builder.userId;
        this.payload = builder.payload;
    }

    @PrePersist
    void onCreate() { this.createdAt = Instant.now(); }

    public static Builder builder() { return new Builder(); }

    public UUID getId() { return id; }
    public String getEventType() { return eventType; }
    public String getSource() { return source; }
    public UUID getUserId() { return userId; }
    public String getPayload() { return payload; }
    public Instant getCreatedAt() { return createdAt; }

    public static class Builder {
        private String eventType;
        private String source;
        private UUID userId;
        private String payload;

        public Builder eventType(String eventType) { this.eventType = eventType; return this; }
        public Builder source(String source) { this.source = source; return this; }
        public Builder userId(UUID userId) { this.userId = userId; return this; }
        public Builder payload(String payload) { this.payload = payload; return this; }
        public AuditLog build() { return new AuditLog(this); }
    }
}
