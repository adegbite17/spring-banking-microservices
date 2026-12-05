package com.bankingapp.auditservice.repository;

import com.bankingapp.auditservice.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {
    List<AuditLog> findAllByUserIdOrderByCreatedAtDesc(UUID userId);
    List<AuditLog> findAllByEventTypeOrderByCreatedAtDesc(String eventType);
}
