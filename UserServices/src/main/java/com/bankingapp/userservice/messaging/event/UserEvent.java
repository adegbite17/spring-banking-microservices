package com.bankingapp.userservice.messaging.event;

import java.util.UUID;

public record UserEvent(
        String eventType,
        UUID userId,
        String email,
        String fullName,
        String phoneNumber
) {}
