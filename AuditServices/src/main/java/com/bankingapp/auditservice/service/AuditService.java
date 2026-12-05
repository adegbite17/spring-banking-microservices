package com.bankingapp.auditservice.service;

import com.bankingapp.auditservice.dto.AuditLogResponse;
import com.bankingapp.auditservice.entity.AuditLog;
import com.bankingapp.auditservice.exception.ResourceNotFoundException;
import com.bankingapp.auditservice.repository.AuditLogRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class AuditService {

    private static final Logger log = LoggerFactory.getLogger(AuditService.class);

    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    public AuditService(AuditLogRepository auditLogRepository, ObjectMapper objectMapper) {
        this.auditLogRepository = auditLogRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public void record(String eventType, String source, UUID userId, Object event) {
        String payload;
        try {
            payload = objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException e) {
            log.error("failed to serialize audit payload, eventType={}", eventType, e);
            payload = "{\"error\":\"serialization failed\"}";
        }
        auditLogRepository.save(AuditLog.builder()
                .eventType(eventType)
                .source(source)
                .userId(userId)
                .payload(payload)
                .build());
    }

    public List<AuditLogResponse> getAll() {
        return auditLogRepository.findAll().stream().map(AuditLogResponse::from).toList();
    }

    public List<AuditLogResponse> getByUserId(UUID userId) {
        return auditLogRepository.findAllByUserIdOrderByCreatedAtDesc(userId)
                .stream().map(AuditLogResponse::from).toList();
    }

    public List<AuditLogResponse> getByEventType(String eventType) {
        return auditLogRepository.findAllByEventTypeOrderByCreatedAtDesc(eventType)
                .stream().map(AuditLogResponse::from).toList();
    }

    public AuditLogResponse getById(UUID id) {
        return AuditLogResponse.from(auditLogRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("audit log not found")));
    }
}
