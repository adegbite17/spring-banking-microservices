package com.bankingapp.userservice.dto;

import jakarta.validation.constraints.*;

public record PasswordChange(
        @NotBlank(message = "Old password is required")
        @Size(min = 10, max = 128, message = "Old password must be between 10 and 128 characters")
        @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^a-zA-Z0-9]).+$",
                message = "Old password must include an uppercase letter, a lowercase letter, a digit and a special character"
        )
        String currentPassword,

        @NotBlank(message = "New password is required")
        @Size(min = 10, max = 128, message = "New password must be between 10 and 128 characters")
        @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^a-zA-Z0-9]).+$",
                message = "New password must include an uppercase letter, a lowercase letter, a digit and a special character"
        )
        String newPassword
) {
}
