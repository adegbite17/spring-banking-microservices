package com.bankingapp.accountservice.dto;

import com.bankingapp.accountservice.entity.AccountStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateAccountStatusRequest(
        @NotNull(message = "status is required")
        AccountStatus status
) {}
