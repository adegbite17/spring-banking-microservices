package com.bankingapp.userservice.controller;

import com.bankingapp.userservice.dto.*;
import com.bankingapp.userservice.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    private UUID authenticatedUserId(){
        String principal = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return UUID.fromString(principal);
    }

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // Rate limit this endpoint at the API gateway, unrestricted registration
    // endpoints are commonly abused for account farming and spam
    @PostMapping("/register")
    public ResponseEntity<UserProfileResponse> register(@Valid @RequestBody RegisterRequest request) {
        UserProfileResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Rate limit this endpoint aggressively at the gateway as well, the
    // account lockout here is a second layer of defense, not the only one
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/verify-email")
    public ResponseEntity<MessageResponse> verifyEmail(@Valid @RequestBody VerifyEmailRequest request) {
        MessageResponse response = authService.verifyEmail(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<MessageResponse> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        MessageResponse response = authService.forgotPassword(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/reset-password")
    public ResponseEntity<MessageResponse> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        MessageResponse response = authService.resetPassword(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/update-profile")
    public ResponseEntity<UserProfileResponse> updateProfile(@Valid @RequestBody UpdateRequest request) {
        UUID userId = authenticatedUserId();
        UserProfileResponse response = authService.updateProfile(request, userId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/password-change")
    public ResponseEntity<UserProfileResponse> passwordChange(@Valid @RequestBody PasswordChange request) {
        UUID userId = authenticatedUserId();
        UserProfileResponse response = authService.passwordChange(request, userId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/resend-verification")
    public ResponseEntity<MessageResponse> resendVerification(
            @Valid @RequestBody ForgotPasswordRequest request) {
        return ResponseEntity.ok(authService.resendVerification(request));
    }
}
