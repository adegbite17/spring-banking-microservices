package com.bankingapp.userservice.dto;

import com.bankingapp.userservice.entity.UserRole;
import jakarta.validation.constraints.NotNull;

public record ChangeRoleRequest(
        @NotNull(message = "role is required")
        UserRole role
) {
}