package com.bankingapp.userservice.dto;

import com.bankingapp.userservice.entity.User;

import java.util.UUID;

public record AdminUserResponse(
        UUID id,
        String email,
        String fullName,
        String phoneNumber,
        String role,
        boolean emailVerified,
        boolean enabled,
        boolean accountLocked,
        int failedLoginAttempts
) {
    public static AdminUserResponse from(User user) {
        return new AdminUserResponse(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getPhoneNumber(),
                user.getRole().name(),
                user.isEmailVerified(),
                user.isEnabled(),
                user.isAccountLocked(),
                user.getFailedLoginAttempts()
        );
    }
}
