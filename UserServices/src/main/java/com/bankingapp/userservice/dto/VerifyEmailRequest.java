package com.bankingapp.userservice.dto;

import jakarta.validation.constraints.*;

public record VerifyEmailRequest (
    @NotBlank(message = "email is required")
    @Email(message = "email must be a valid address")
    String email,

    @NotBlank(message = "code is required")
    @Pattern(regexp = "^\\d{6}$", message = "code must be 6 digits")
    String code
){

}
