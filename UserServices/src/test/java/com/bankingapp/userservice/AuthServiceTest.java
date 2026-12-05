package com.bankingapp.userservice;

import com.bankingapp.userservice.dto.*;
import com.bankingapp.userservice.entity.User;
import com.bankingapp.userservice.entity.UserRole;
import com.bankingapp.userservice.exception.*;
import com.bankingapp.userservice.messaging.UserEventPublisher;
import com.bankingapp.userservice.repository.UserRepository;
import com.bankingapp.userservice.security.JwtTokenProvider;
import com.bankingapp.userservice.service.AuthService;
import com.bankingapp.userservice.service.MailService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UserRepository userRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Mock JwtTokenProvider jwtTokenProvider;
    @Mock MailService mailService;
    @Mock UserEventPublisher eventPublisher;

    @InjectMocks AuthService authService;

    private User verifiedUser;
    private final UUID userId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        verifiedUser = User.builder()
                .email("test@example.com")
                .passwordHash("hashed")
                .fullName("Test User")
                .phoneNumber("+1234567890")
                .username("testuser")
                .emailVerified(true)
                .enabled(true)
                .accountLocked(false)
                .failedLoginAttempts(0)
                .build();
    }

    // --- register ---

    @Test
    void register_duplicateEmail_throwsDuplicateResourceException() {
        when(userRepository.existsByEmail(anyString())).thenReturn(true);
        RegisterRequest req = new RegisterRequest("test@example.com", "Password1!", "123 St", "user1",
                LocalDate.of(1990, 1, 1), "Test User", "+1234567890");
        assertThatThrownBy(() -> authService.register(req))
                .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void register_success_savesUserAndPublishesEvent() {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.existsByPhoneNumber(anyString())).thenReturn(false);
        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashed");
        User saved = User.builder().email("test@example.com").passwordHash("hashed")
                .fullName("Test User").phoneNumber("+1234567890").username("testuser")
                .emailVerified(false).enabled(false).build();
        when(userRepository.save(any(User.class))).thenReturn(saved);

        RegisterRequest req = new RegisterRequest("test@example.com", "Password1!", "123 St", "testuser",
                LocalDate.of(1990, 1, 1), "Test User", "+1234567890");
        UserProfileResponse result = authService.register(req);

        assertThat(result.email()).isEqualTo("test@example.com");
        verify(mailService).send(anyString(), anyString(), anyString());
        verify(eventPublisher).publish(any());
    }

    // --- login ---

    @Test
    void login_unknownEmail_throwsInvalidCredentials() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        assertThatThrownBy(() -> authService.login(new LoginRequest("no@one.com", "pass")))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void login_lockedAccount_throwsAccountLocked() {
        verifiedUser.setAccountLocked(true);
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(verifiedUser));
        assertThatThrownBy(() -> authService.login(new LoginRequest("test@example.com", "pass")))
                .isInstanceOf(AccountLockedException.class);
    }

    @Test
    void login_unverifiedEmail_throwsEmailNotVerified() {
        verifiedUser.setEmailVerified(false);
        verifiedUser.setEnabled(false);
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(verifiedUser));
        assertThatThrownBy(() -> authService.login(new LoginRequest("test@example.com", "pass")))
                .isInstanceOf(EmailNotVerifiedException.class);
    }

    @Test
    void login_wrongPassword_throwsInvalidCredentials() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(verifiedUser));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);
        assertThatThrownBy(() -> authService.login(new LoginRequest("test@example.com", "wrong")))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void login_fiveFailures_locksAccount() {
        verifiedUser.setFailedLoginAttempts(4);
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(verifiedUser));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);
        when(userRepository.save(any())).thenReturn(verifiedUser);

        assertThatThrownBy(() -> authService.login(new LoginRequest("test@example.com", "wrong")))
                .isInstanceOf(InvalidCredentialsException.class);

        assertThat(verifiedUser.isAccountLocked()).isTrue();
        assertThat(verifiedUser.getFailedLoginAttempts()).isEqualTo(5);
    }

    @Test
    void login_success_resetsAttemptsAndReturnsToken() {
        verifiedUser.setFailedLoginAttempts(2);
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(verifiedUser));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);
        when(jwtTokenProvider.generateToken(any(), anyString(), anyString())).thenReturn("jwt-token");
        when(jwtTokenProvider.getExpirationSeconds()).thenReturn(3600L);
        when(userRepository.save(any())).thenReturn(verifiedUser);

        AuthResponse result = authService.login(new LoginRequest("test@example.com", "Password1!"));

        assertThat(result.accessToken()).isEqualTo("jwt-token");
        assertThat(verifiedUser.getFailedLoginAttempts()).isEqualTo(0);
        verify(eventPublisher).publish(any());
    }

    // --- verifyEmail ---

    @Test
    void verifyEmail_expiredCode_throwsInvalidVerificationCode() {
        verifiedUser.setEmailVerificationCodeHash("hash");
        verifiedUser.setEmailVerificationCodeExpiresAt(Instant.now().minusSeconds(60));
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(verifiedUser));

        assertThatThrownBy(() -> authService.verifyEmail(new VerifyEmailRequest("test@example.com", "123456")))
                .isInstanceOf(InvalidVerificationCodeException.class);
    }

    @Test
    void verifyEmail_wrongCode_throwsInvalidVerificationCode() {
        verifiedUser.setEmailVerificationCodeHash("hash");
        verifiedUser.setEmailVerificationCodeExpiresAt(Instant.now().plusSeconds(600));
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(verifiedUser));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);

        assertThatThrownBy(() -> authService.verifyEmail(new VerifyEmailRequest("test@example.com", "000000")))
                .isInstanceOf(InvalidVerificationCodeException.class);
    }

    @Test
    void verifyEmail_success_enablesUser() {
        verifiedUser.setEmailVerified(false);
        verifiedUser.setEnabled(false);
        verifiedUser.setEmailVerificationCodeHash("hash");
        verifiedUser.setEmailVerificationCodeExpiresAt(Instant.now().plusSeconds(600));
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(verifiedUser));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);
        when(userRepository.save(any())).thenReturn(verifiedUser);

        MessageResponse result = authService.verifyEmail(new VerifyEmailRequest("test@example.com", "123456"));

        assertThat(result.message()).contains("verified");
        assertThat(verifiedUser.isEmailVerified()).isTrue();
        assertThat(verifiedUser.isEnabled()).isTrue();
    }

    // --- resetPassword ---

    @Test
    void resetPassword_expiredCode_throwsInvalidVerificationCode() {
        verifiedUser.setPasswordResetCodeHash("hash");
        verifiedUser.setPasswordResetCodeExpiresAt(Instant.now().minusSeconds(60));
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(verifiedUser));

        assertThatThrownBy(() -> authService.resetPassword(
                new ResetPasswordRequest("test@example.com", "123456", "NewPassword1!")))
                .isInstanceOf(InvalidVerificationCodeException.class);
    }

    @Test
    void resetPassword_success_unlocksAndResetsAttempts() {
        verifiedUser.setAccountLocked(true);
        verifiedUser.setFailedLoginAttempts(5);
        verifiedUser.setPasswordResetCodeHash("hash");
        verifiedUser.setPasswordResetCodeExpiresAt(Instant.now().plusSeconds(600));
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(verifiedUser));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);
        when(passwordEncoder.encode(anyString())).thenReturn("newHash");
        when(userRepository.save(any())).thenReturn(verifiedUser);

        MessageResponse result = authService.resetPassword(
                new ResetPasswordRequest("test@example.com", "123456", "NewPassword1!"));

        assertThat(result.message()).contains("reset");
        assertThat(verifiedUser.isAccountLocked()).isFalse();
        assertThat(verifiedUser.getFailedLoginAttempts()).isEqualTo(0);
    }

    // --- passwordChange ---

    @Test
    void passwordChange_wrongCurrentPassword_throwsInvalidCredentials() {
        when(userRepository.findById(any(UUID.class))).thenReturn(Optional.of(verifiedUser));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);

        assertThatThrownBy(() -> authService.passwordChange(
                new PasswordChange("WrongPass1!", "NewPassword1!"), userId))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void passwordChange_success_updatesHash() {
        when(userRepository.findById(any(UUID.class))).thenReturn(Optional.of(verifiedUser));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);
        when(passwordEncoder.encode(anyString())).thenReturn("newHash");
        when(userRepository.save(any())).thenReturn(verifiedUser);

        authService.passwordChange(new PasswordChange("OldPassword1!", "NewPassword1!"), userId);

        assertThat(verifiedUser.getPasswordHash()).isEqualTo("newHash");
    }
}
