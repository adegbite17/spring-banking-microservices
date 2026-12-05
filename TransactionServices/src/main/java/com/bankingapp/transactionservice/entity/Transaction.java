package com.bankingapp.transactionservice.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "transaction", indexes = {
        @Index(name = "idx_transaction_source_account_id", columnList = "source_account_id"),
        @Index(name = "idx_transaction_target_account_id", columnList = "target_account_id")
})
public class Transaction {

    @Id
    @GeneratedValue
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TransactionType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TransactionStatus status = TransactionStatus.COMPLETED;

    @Column(name = "source_account_id")
    private UUID sourceAccountId;

    @Column(name = "target_account_id")
    private UUID targetAccountId;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(length = 255)
    private String description;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Transaction() {}

    private Transaction(Builder builder) {
        this.type = builder.type;
        this.status = builder.status;
        this.sourceAccountId = builder.sourceAccountId;
        this.targetAccountId = builder.targetAccountId;
        this.amount = builder.amount;
        this.currency = builder.currency;
        this.description = builder.description;
    }

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now();
    }

    public static Builder builder() { return new Builder(); }

    public UUID getId() { return id; }
    public TransactionType getType() { return type; }
    public TransactionStatus getStatus() { return status; }
    public UUID getSourceAccountId() { return sourceAccountId; }
    public UUID getTargetAccountId() { return targetAccountId; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public String getDescription() { return description; }
    public Instant getCreatedAt() { return createdAt; }

    public static class Builder {
        private TransactionType type;
        private TransactionStatus status = TransactionStatus.COMPLETED;
        private UUID sourceAccountId;
        private UUID targetAccountId;
        private BigDecimal amount;
        private String currency;
        private String description;

        public Builder type(TransactionType type) { this.type = type; return this; }
        public Builder status(TransactionStatus status) { this.status = status; return this; }
        public Builder sourceAccountId(UUID sourceAccountId) { this.sourceAccountId = sourceAccountId; return this; }
        public Builder targetAccountId(UUID targetAccountId) { this.targetAccountId = targetAccountId; return this; }
        public Builder amount(BigDecimal amount) { this.amount = amount; return this; }
        public Builder currency(String currency) { this.currency = currency; return this; }
        public Builder description(String description) { this.description = description; return this; }
        public Transaction build() { return new Transaction(this); }
    }
}
