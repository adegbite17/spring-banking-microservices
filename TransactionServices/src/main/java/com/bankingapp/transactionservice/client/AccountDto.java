package com.bankingapp.transactionservice.client;

import java.math.BigDecimal;
import java.util.UUID;

public record AccountDto(
        UUID id,
        UUID userId,
        String accountNumber,
        String type,
        String status,
        BigDecimal balance,
        String currency
) {}
