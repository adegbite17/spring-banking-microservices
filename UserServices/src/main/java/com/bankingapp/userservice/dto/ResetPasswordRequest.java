package com.bankingapp.userservice.dto;

import jakarta.validation.constraints.*;

public record ResetPasswordRequest(
        @NotBlank(message = "email is required")
        @Email(message = "email must be a valid address")
        String email,

        @NotBlank(message = "code is required")
        @Pattern(regexp = "^\\d{6}$", message = "code must be 6 digits")
        String code,

        @NotBlank(message = "new password is required")
        @Size(min = 10, max = 128, message = "new password must be between 10 and 128 characters")
        @Pattern(
                regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^a-zA-Z0-9]).+$",
                message = "new password must include an uppercase letter, a lowercase letter, a digit and a special character"
        )
        String newPassword
) {
}
