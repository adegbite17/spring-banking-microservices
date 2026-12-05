package com.bankingapp.userservice.dto;

import jakarta.validation.constraints.*;

public record ForgotPasswordRequest (
        @NotBlank(message = "email is required")
        @Email(message = "email must be a valid address")
        String email
){
}
