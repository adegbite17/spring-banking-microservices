package com.bankingapp.userservice.dto;

import com.bankingapp.userservice.entity.User;

import java.util.UUID;

// Never return the User entity directly from a controller. This response
// type is the explicit contract with the client and deliberately leaves
// out passwordHash, failedLoginAttempts and accountLocked.
public record UserProfileResponse(
        UUID id,
        String email,
        String fullName,
        String phoneNumber,
        String role
) {
    public static UserProfileResponse from(User user) {
        return new UserProfileResponse(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getPhoneNumber(),
                user.getRole().name()
        );
    }
}
