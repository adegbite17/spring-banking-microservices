package com.bankingapp.transactionservice.dto;

import com.bankingapp.transactionservice.entity.Transaction;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransactionResponse(
        UUID id,
        String type,
        String status,
        UUID sourceAccountId,
        UUID targetAccountId,
        BigDecimal amount,
        String currency,
        String description,
        Instant createdAt
) {
    public static TransactionResponse from(Transaction t) {
        return new TransactionResponse(
                t.getId(),
                t.getType().name(),
                t.getStatus().name(),
                t.getSourceAccountId(),
                t.getTargetAccountId(),
                t.getAmount(),
                t.getCurrency(),
                t.getDescription(),
                t.getCreatedAt()
        );
    }
}
