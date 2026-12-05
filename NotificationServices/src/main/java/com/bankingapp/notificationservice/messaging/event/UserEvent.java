package com.bankingapp.notificationservice.messaging.event;

import java.util.UUID;

public record UserEvent(
        String eventType,   // USER_REGISTERED, USER_LOGIN
        UUID userId,
        String email,
        String fullName,
        String phoneNumber
) {}
