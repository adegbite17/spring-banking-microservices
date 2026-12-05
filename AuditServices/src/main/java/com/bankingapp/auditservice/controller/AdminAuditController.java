package com.bankingapp.auditservice.controller;

import com.bankingapp.auditservice.dto.AuditLogResponse;
import com.bankingapp.auditservice.service.AuditService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/audit")
public class AdminAuditController {

    private final AuditService auditService;

    public AdminAuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    @GetMapping
    public ResponseEntity<List<AuditLogResponse>> getAll() {
        return ResponseEntity.ok(auditService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AuditLogResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(auditService.getById(id));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<AuditLogResponse>> getByUser(@PathVariable UUID userId) {
        return ResponseEntity.ok(auditService.getByUserId(userId));
    }

    @GetMapping("/event/{eventType}")
    public ResponseEntity<List<AuditLogResponse>> getByEventType(@PathVariable String eventType) {
        return ResponseEntity.ok(auditService.getByEventType(eventType));
    }
}
