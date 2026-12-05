package com.bankingapp.notificationservice.dto;

import com.bankingapp.notificationservice.entity.Notification;

import java.time.Instant;
import java.util.UUID;

public record NotificationResponse(
        UUID id,
        UUID userId,
        String type,
        String channel,
        String subject,
        String body,
        boolean read,
        Instant createdAt
) {
    public static NotificationResponse from(Notification n) {
        return new NotificationResponse(
                n.getId(), n.getUserId(), n.getType(),
                n.getChannel().name(), n.getSubject(), n.getBody(),
                n.isRead(), n.getCreatedAt()
        );
    }
}
