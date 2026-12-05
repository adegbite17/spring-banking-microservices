package com.bankingapp.accountservice.messaging.event;

import java.util.UUID;

public record AccountEvent(
        String eventType,
        UUID userId,
        String email,
        String phoneNumber,
        String accountNumber,
        String accountType,
        String status
) {}
