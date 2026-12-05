package com.bankingapp.userservice.service;

import com.bankingapp.userservice.dto.*;
import com.bankingapp.userservice.entity.User;
import com.bankingapp.userservice.exception.*;
import com.bankingapp.userservice.messaging.UserEventPublisher;
import com.bankingapp.userservice.messaging.event.UserEvent;
import com.bankingapp.userservice.repository.UserRepository;
import com.bankingapp.userservice.security.JwtTokenProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final Duration EMAIL_VERIFICATION_CODE_TTL = Duration.ofMinutes(10);
    private static final Duration PASSWORD_RESET_CODE_TTL = Duration.ofMinutes(10);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final MailService mailService;
    private final UserEventPublisher eventPublisher;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtTokenProvider jwtTokenProvider,
                       MailService mailService,
                       UserEventPublisher eventPublisher) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
        this.mailService = mailService;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public UserProfileResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email()) || userRepository.existsByPhoneNumber(request.phoneNumber())
                || userRepository.existsByUsername(request.username())) {
            throw new DuplicateResourceException("an account with these details already exists");
        }

        User user = User.builder()
                .email(request.email().toLowerCase())
                .passwordHash(passwordEncoder.encode(request.password()))
                .fullName(request.fullName())
                .phoneNumber(request.phoneNumber())
                .address(request.address())
                .username(request.username().toLowerCase())
                .dateOfBirth(request.dateOfBirth())
                .enabled(false)
                .emailVerified(false)
                .build();

        User saved = userRepository.save(user);
        issueEmailVerificationCode(saved);
        log.info("new user registered, verification pending, userId={}", saved.getId());
        eventPublisher.publish(new UserEvent("USER_REGISTERED", saved.getId(),
                saved.getEmail(), saved.getFullName(), saved.getPhoneNumber()));
        return UserProfileResponse.from(saved);
    }

    @Transactional
    public MessageResponse verifyEmail(VerifyEmailRequest request) {
        User user = userRepository.findByEmail(request.email().toLowerCase())
                .orElseThrow(() -> new InvalidVerificationCodeException("invalid or expired code"));

        if (user.getEmailVerificationCodeHash() == null
                || user.getEmailVerificationCodeExpiresAt() == null
                || user.getEmailVerificationCodeExpiresAt().isBefore(Instant.now())
                || !passwordEncoder.matches(request.code(), user.getEmailVerificationCodeHash())) {
            throw new InvalidVerificationCodeException("invalid or expired code");
        }

        user.setEmailVerified(true);
        user.setEnabled(true);
        user.setEmailVerificationCodeHash(null);
        user.setEmailVerificationCodeExpiresAt(null);
        userRepository.save(user);
        return new MessageResponse("email verified successfully");
    }

    @Transactional
    public MessageResponse resendVerification(ForgotPasswordRequest request) {
        userRepository.findByEmail(request.email().toLowerCase())
                .ifPresent(this::issueEmailVerificationCode);
        return new MessageResponse("if that email is registered and unverified, a verification code has been sent");
    }

    @Transactional
    public MessageResponse forgotPassword(ForgotPasswordRequest request) {
        userRepository.findByEmail(request.email().toLowerCase())
                .ifPresent(this::issuePasswordResetCode);
        return new MessageResponse("if that email is registered, a reset code has been sent");
    }

    @Transactional
    public MessageResponse resetPassword(ResetPasswordRequest request) {
        User user = userRepository.findByEmail(request.email().toLowerCase())
                .orElseThrow(() -> new InvalidVerificationCodeException("invalid or expired code"));

        if (user.getPasswordResetCodeHash() == null
                || user.getPasswordResetCodeExpiresAt() == null
                || user.getPasswordResetCodeExpiresAt().isBefore(Instant.now())
                || !passwordEncoder.matches(request.code(), user.getPasswordResetCodeHash())) {
            throw new InvalidVerificationCodeException("invalid or expired code");
        }

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        user.setPasswordResetCodeHash(null);
        user.setPasswordResetCodeExpiresAt(null);
        user.setFailedLoginAttempts(0);
        user.setAccountLocked(false);
        userRepository.save(user);
        return new MessageResponse("password reset successful");
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email().toLowerCase())
                .orElseThrow(() -> new InvalidCredentialsException("invalid email or password"));

        if (user.isAccountLocked()) {
            log.warn("login attempt on locked account, userId={}", user.getId());
            throw new AccountLockedException("account is locked");
        }

        if (!user.isEnabled() || !user.isEmailVerified()) {
            throw new EmailNotVerifiedException();
        }

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            registerFailedAttempt(user);
            throw new InvalidCredentialsException("invalid email or password");
        }

        if (user.getFailedLoginAttempts() > 0) {
            user.setFailedLoginAttempts(0);
            userRepository.save(user);
        }

        String token = jwtTokenProvider.generateToken(user.getId(), user.getEmail(), user.getRole().name());
        log.info("successful login, userId={}", user.getId());
        eventPublisher.publish(new UserEvent("USER_LOGIN", user.getId(),
                user.getEmail(), user.getFullName(), user.getPhoneNumber()));
        return new AuthResponse(token, "Bearer", jwtTokenProvider.getExpirationSeconds());
    }

    @Transactional
    public UserProfileResponse updateProfile(UpdateRequest request, UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new InvalidCredentialsException("user not found"));
        user.setFullName(request.fullName());
        user.setPhoneNumber(request.phoneNumber());
        user.setEmail(request.email());
        user.setAddress(request.address());
        return UserProfileResponse.from(userRepository.save(user));
    }

    @Transactional
    public UserProfileResponse passwordChange(PasswordChange request, UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new InvalidCredentialsException("user not found"));
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash()))
            throw new InvalidCredentialsException("Current password is incorrect");
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        return UserProfileResponse.from(userRepository.save(user));
    }

    private void issueEmailVerificationCode(User user) {
        String code = generateSixDigitCode();
        user.setEmailVerificationCodeHash(passwordEncoder.encode(code));
        user.setEmailVerificationCodeExpiresAt(Instant.now().plus(EMAIL_VERIFICATION_CODE_TTL));
        userRepository.save(user);
        mailService.send(user.getEmail(), "Verify your account",
                "Your verification code is: " + code + "\nCode expires in 10 minutes.");
    }

    private void issuePasswordResetCode(User user) {
        String code = generateSixDigitCode();
        user.setPasswordResetCodeHash(passwordEncoder.encode(code));
        user.setPasswordResetCodeExpiresAt(Instant.now().plus(PASSWORD_RESET_CODE_TTL));
        userRepository.save(user);
        mailService.send(user.getEmail(), "Reset your password",
                "Your password reset code is: " + code + "\nCode expires in 10 minutes.");
    }

    private String generateSixDigitCode() {
        return String.valueOf(ThreadLocalRandom.current().nextInt(100000, 1_000_000));
    }

    private void registerFailedAttempt(User user) {
        int attempts = user.getFailedLoginAttempts() + 1;
        user.setFailedLoginAttempts(attempts);
        if (attempts >= MAX_FAILED_ATTEMPTS) {
            user.setAccountLocked(true);
            log.warn("account locked after repeated failed logins, userId={}", user.getId());
        }
        userRepository.save(user);
    }
}
