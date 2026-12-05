package com.bankingapp.auditservice.dto;

import com.bankingapp.auditservice.entity.AuditLog;

import java.time.Instant;
import java.util.UUID;

public record AuditLogResponse(
        UUID id,
        String eventType,
        String source,
        UUID userId,
        String payload,
        Instant createdAt
) {
    public static AuditLogResponse from(AuditLog log) {
        return new AuditLogResponse(
                log.getId(), log.getEventType(), log.getSource(),
                log.getUserId(), log.getPayload(), log.getCreatedAt());
    }
}
