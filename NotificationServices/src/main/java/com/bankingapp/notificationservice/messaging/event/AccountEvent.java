package com.bankingapp.notificationservice.messaging.event;

import java.util.UUID;

public record AccountEvent(
        String eventType,   // ACCOUNT_OPENED, ACCOUNT_STATUS_CHANGED
        UUID userId,
        String email,
        String phoneNumber,
        String accountNumber,
        String accountType,
        String status
) {}
