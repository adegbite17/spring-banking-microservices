package com.bankingapp.auditservice;

import com.bankingapp.auditservice.dto.AuditLogResponse;
import com.bankingapp.auditservice.entity.AuditLog;
import com.bankingapp.auditservice.exception.ResourceNotFoundException;
import com.bankingapp.auditservice.messaging.event.UserEvent;
import com.bankingapp.auditservice.repository.AuditLogRepository;
import com.bankingapp.auditservice.service.AuditService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuditServiceTest {

    @Mock AuditLogRepository auditLogRepository;
    @Mock ObjectMapper objectMapper;

    @InjectMocks AuditService auditService;

    private UUID userId;
    private AuditLog auditLog;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        auditLog = AuditLog.builder()
                .eventType("USER_REGISTERED")
                .source("USER")
                .userId(userId)
                .payload("{\"eventType\":\"USER_REGISTERED\"}")
                .build();
    }

    // ── record ────────────────────────────────────────────────────────────────

    @Test
    void record_serializesPayloadAndSaves() throws JsonProcessingException {
        UserEvent event = new UserEvent("USER_REGISTERED", userId, "u@example.com", "Test User", "+1");
        when(objectMapper.writeValueAsString(event)).thenReturn("{\"eventType\":\"USER_REGISTERED\"}");
        when(auditLogRepository.save(any())).thenReturn(auditLog);

        auditService.record("USER_REGISTERED", "USER", userId, event);

        ArgumentCaptor<AuditLog> captor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository).save(captor.capture());
        assertThat(captor.getValue().getEventType()).isEqualTo("USER_REGISTERED");
        assertThat(captor.getValue().getSource()).isEqualTo("USER");
        assertThat(captor.getValue().getUserId()).isEqualTo(userId);
        assertThat(captor.getValue().getPayload()).isEqualTo("{\"eventType\":\"USER_REGISTERED\"}");
    }

    @Test
    void record_serializationFails_savesErrorPayload() throws JsonProcessingException {
        when(objectMapper.writeValueAsString(any())).thenThrow(new JsonProcessingException("fail") {});
        when(auditLogRepository.save(any())).thenReturn(auditLog);

        auditService.record("USER_REGISTERED", "USER", userId, new Object());

        ArgumentCaptor<AuditLog> captor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository).save(captor.capture());
        assertThat(captor.getValue().getPayload()).contains("serialization failed");
    }

    @Test
    void record_nullUserId_savesWithNullUserId() throws JsonProcessingException {
        when(objectMapper.writeValueAsString(any())).thenReturn("{}");
        when(auditLogRepository.save(any())).thenReturn(auditLog);

        auditService.record("ACCOUNT_OPENED", "ACCOUNT", null, new Object());

        ArgumentCaptor<AuditLog> captor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository).save(captor.capture());
        assertThat(captor.getValue().getUserId()).isNull();
    }

    // ── getAll ────────────────────────────────────────────────────────────────

    @Test
    void getAll_returnsMappedList() {
        when(auditLogRepository.findAll()).thenReturn(List.of(auditLog));

        List<AuditLogResponse> result = auditService.getAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).eventType()).isEqualTo("USER_REGISTERED");
        assertThat(result.get(0).source()).isEqualTo("USER");
    }

    @Test
    void getAll_empty_returnsEmptyList() {
        when(auditLogRepository.findAll()).thenReturn(List.of());

        assertThat(auditService.getAll()).isEmpty();
    }

    // ── getByUserId ───────────────────────────────────────────────────────────

    @Test
    void getByUserId_returnsMappedList() {
        when(auditLogRepository.findAllByUserIdOrderByCreatedAtDesc(userId))
                .thenReturn(List.of(auditLog));

        List<AuditLogResponse> result = auditService.getByUserId(userId);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).userId()).isEqualTo(userId);
    }

    @Test
    void getByUserId_noLogs_returnsEmptyList() {
        when(auditLogRepository.findAllByUserIdOrderByCreatedAtDesc(userId))
                .thenReturn(List.of());

        assertThat(auditService.getByUserId(userId)).isEmpty();
    }

    // ── getByEventType ────────────────────────────────────────────────────────

    @Test
    void getByEventType_returnsMappedList() {
        when(auditLogRepository.findAllByEventTypeOrderByCreatedAtDesc("USER_REGISTERED"))
                .thenReturn(List.of(auditLog));

        List<AuditLogResponse> result = auditService.getByEventType("USER_REGISTERED");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).eventType()).isEqualTo("USER_REGISTERED");
    }

    @Test
    void getByEventType_unknownType_returnsEmptyList() {
        when(auditLogRepository.findAllByEventTypeOrderByCreatedAtDesc("UNKNOWN"))
                .thenReturn(List.of());

        assertThat(auditService.getByEventType("UNKNOWN")).isEmpty();
    }

    // ── getById ───────────────────────────────────────────────────────────────

    @Test
    void getById_found_returnsResponse() {
        UUID logId = UUID.randomUUID();
        when(auditLogRepository.findById(logId)).thenReturn(Optional.of(auditLog));

        AuditLogResponse result = auditService.getById(logId);

        assertThat(result.eventType()).isEqualTo("USER_REGISTERED");
        assertThat(result.source()).isEqualTo("USER");
    }

    @Test
    void getById_notFound_throwsResourceNotFoundException() {
        UUID logId = UUID.randomUUID();
        when(auditLogRepository.findById(logId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> auditService.getById(logId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("audit log not found");
    }
}
