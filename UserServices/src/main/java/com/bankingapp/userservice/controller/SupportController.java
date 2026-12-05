package com.bankingapp.userservice.controller;

import com.bankingapp.userservice.dto.AdminUserResponse;
import com.bankingapp.userservice.service.AdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/support/users")
public class SupportController {

    private final AdminService adminService;

    public SupportController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping
    public ResponseEntity<List<AdminUserResponse>> getAllUsers() {
        return ResponseEntity.ok(adminService.getAllUsers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AdminUserResponse> getUser(@PathVariable UUID id) {
        return ResponseEntity.ok(adminService.getUserById(id));
    }

    @PatchMapping("/{id}/unlock")
    public ResponseEntity<AdminUserResponse> unlockAccount(@PathVariable UUID id) {
        return ResponseEntity.ok(adminService.unlockAccount(id));
    }
}
