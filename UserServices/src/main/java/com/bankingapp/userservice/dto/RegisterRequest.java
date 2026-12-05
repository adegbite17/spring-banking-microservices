package com.bankingapp.userservice.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record RegisterRequest(

        @NotBlank(message = "email is required")
        @Email(message = "email must be a valid address")
        @Size(max = 254)
        String email,

        // Requires at least one uppercase letter, one lowercase letter, one
        // digit and one special character, minimum length 10. Reject weak
        // passwords at the boundary instead of relying on the hash alone.
        @NotBlank(message = "password is required")
        @Size(min = 10, max = 128, message = "password must be between 10 and 128 characters")
        @Pattern(
                regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^a-zA-Z0-9]).+$",
                message = "password must include an uppercase letter, a lowercase letter, a digit and a special character"
        )
        String password,

        @NotBlank(message = "address is required")
        @Size(max=900, message = "address must be 900 characters")
        String address,

        @NotBlank(message = "username is required")
        @Size(min= 3, max = 50, message = "username must be between 3 and 50 characters")
        @Pattern(regexp = "^[a-zA-Z0-9_.-]+$", message = "username can contain letters, numbers, underscore, dot and hyphen")
        String username,

        @NotNull(message = "date of birth is required")
        @Past(message = "date of birth must be in the past")
        LocalDate dateOfBirth,

        @NotBlank(message = "full name is required")
        @Size(max = 120)
        String fullName,

        @NotBlank(message = "phone number is required")
        @Pattern(regexp = "^\\+?[0-9]{10,15}$", message = "phone number must be a valid international format")
        String phoneNumber
) {
}
