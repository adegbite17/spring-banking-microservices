package com.bankingapp.userservice.dto;
import jakarta.validation.constraints.*;

public record UpdateRequest(
        @NotBlank(message = "full name is required")
        @Size(max = 120)
        String fullName,

        @NotBlank(message = "Email is Required")
        @Email(message = "Email must be a valid email address")
        String email,

        @NotBlank(message = "phone number is required")
        @Pattern(regexp = "^\\+?[0-9]{10,15}$", message = "phone number must be a valid international format")
        String phoneNumber,

        @NotBlank(message = "address is required")
        @Size(max=900, message = "address must be 900 characters")
        String address) {
}
