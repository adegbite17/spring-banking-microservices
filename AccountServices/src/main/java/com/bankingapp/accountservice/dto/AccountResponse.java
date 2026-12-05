package com.bankingapp.accountservice.dto;

import com.bankingapp.accountservice.entity.Account;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record AccountResponse(
        UUID id,
        UUID userId,
        String accountNumber,
        String type,
        String status,
        BigDecimal balance,
        String currency,
        Instant createdAt
) {
    public static AccountResponse from(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getUserId(),
                account.getAccountNumber(),
                account.getType().name(),
                account.getStatus().name(),
                account.getBalance(),
                account.getCurrency(),
                account.getCreatedAt()
        );
    }
}
