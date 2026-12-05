package com.bankingapp.userservice.controller;

import com.bankingapp.userservice.dto.AdminUserResponse;
import com.bankingapp.userservice.dto.ChangeRoleRequest;
import com.bankingapp.userservice.dto.MessageResponse;
import com.bankingapp.userservice.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/users")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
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

    @PatchMapping("/{id}/lock")
    public ResponseEntity<AdminUserResponse> lockAccount(@PathVariable UUID id) {
        return ResponseEntity.ok(adminService.setAccountLocked(id, true));
    }

    @PatchMapping("/{id}/unlock")
    public ResponseEntity<AdminUserResponse> unlockAccount(@PathVariable UUID id) {
        return ResponseEntity.ok(adminService.setAccountLocked(id, false));
    }

    @PatchMapping("/{id}/disable")
    public ResponseEntity<AdminUserResponse> disableAccount(@PathVariable UUID id) {
        return ResponseEntity.ok(adminService.setAccountEnabled(id, false));
    }

    @PatchMapping("/{id}/enable")
    public ResponseEntity<AdminUserResponse> enableAccount(@PathVariable UUID id) {
        return ResponseEntity.ok(adminService.setAccountEnabled(id, true));
    }

    @PatchMapping("/{id}/role")
    public ResponseEntity<AdminUserResponse> changeRole(@PathVariable UUID id,
                                                        @Valid @RequestBody ChangeRoleRequest request) {
        return ResponseEntity.ok(adminService.changeRole(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> deleteUser(@PathVariable UUID id) {
        return ResponseEntity.ok(adminService.deleteUser(id));
    }
}
