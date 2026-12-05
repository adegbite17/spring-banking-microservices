package com.bankingapp.auditservice.messaging.event;

import java.math.BigDecimal;
import java.util.UUID;

public record TransactionEvent(String eventType, UUID userId, String email, String phoneNumber,
                               String accountNumber, BigDecimal amount, String currency, String description) {}
