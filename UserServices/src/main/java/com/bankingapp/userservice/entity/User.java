package com.bankingapp.userservice.entity;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "app_user", indexes = {
        @Index(name = "idx_app_user_email", columnList = "email", unique = true)
})
public class User {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false, unique = true, length = 254)
    private String email;

    @Column(name = "email_verified", nullable = false)
    private boolean emailVerified = false;

    @Column(name = "email_verification_code_hash", length = 255)
    private String emailVerificationCodeHash;

    @Column(name = "email_verification_code_expires_at")
    private Instant emailVerificationCodeExpiresAt;

    @Column(name = "password_reset_code_hash", length = 255)
    private String passwordResetCodeHash;

    @Column(name = "password_reset_code_expires_at")
    private Instant passwordResetCodeExpiresAt;

    @Column(name = "username", unique = true, length = 50)
    private String username;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "full_name", nullable = false, length = 120)
    private String fullName;

    @Column(name = "address", length = 900)
    private String address;

    @Column(name = "date_of_birth")
    private java.time.LocalDate dateOfBirth;

    @Column(name = "phone_number", nullable = false, unique = true, length = 20)
    private String phoneNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserRole role = UserRole.ROLE_CUSTOMER;

    @Column(nullable = false)
    private boolean enabled = true;

    @Column(name = "account_locked", nullable = false)
    private boolean accountLocked = false;

    @Column(name = "failed_login_attempts", nullable = false)
    private int failedLoginAttempts = 0;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected User() {
    }

    private User(Builder builder) {
        this.email = builder.email;
        this.address = builder.address;
        this.dateOfBirth = builder.dateOfBirth;
        this.emailVerified = builder.emailVerified;
        this.emailVerificationCodeHash = builder.emailVerificationCodeHash;
        this.emailVerificationCodeExpiresAt = builder.emailVerificationCodeExpiresAt;
        this.passwordResetCodeHash = builder.passwordResetCodeHash;
        this.passwordResetCodeExpiresAt = builder.passwordResetCodeExpiresAt;
        this.username = builder.username;
        this.passwordHash = builder.passwordHash;
        this.fullName = builder.fullName;
        this.phoneNumber = builder.phoneNumber;
        this.role = builder.role;
        this.enabled = builder.enabled;
        this.accountLocked = builder.accountLocked;
        this.failedLoginAttempts = builder.failedLoginAttempts;
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public static Builder builder() {
        return new Builder();
    }

    public UUID getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public boolean isEmailVerified() { return emailVerified; }
    public void setEmailVerified(boolean emailVerified) { this.emailVerified = emailVerified; }

    public String getEmailVerificationCodeHash() { return emailVerificationCodeHash; }
    public void setEmailVerificationCodeHash(String value) { this.emailVerificationCodeHash = value; }

    public Instant getEmailVerificationCodeExpiresAt() { return emailVerificationCodeExpiresAt; }
    public void setEmailVerificationCodeExpiresAt(Instant value) { this.emailVerificationCodeExpiresAt = value; }

    public String getPasswordResetCodeHash() { return passwordResetCodeHash; }
    public void setPasswordResetCodeHash(String value) { this.passwordResetCodeHash = value; }

    public Instant getPasswordResetCodeExpiresAt() { return passwordResetCodeExpiresAt; }
    public void setPasswordResetCodeExpiresAt(Instant value) { this.passwordResetCodeExpiresAt = value; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public java.time.LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(java.time.LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isAccountLocked() {
        return accountLocked;
    }

    public void setAccountLocked(boolean accountLocked) {
        this.accountLocked = accountLocked;
    }

    public int getFailedLoginAttempts() {
        return failedLoginAttempts;
    }

    public void setFailedLoginAttempts(int failedLoginAttempts) {
        this.failedLoginAttempts = failedLoginAttempts;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public static class Builder {
        private String email;
        private String passwordHash;
        private String fullName;
        private String phoneNumber;
        private String username;
        private String address;
        private java.time.LocalDate dateOfBirth;
        private boolean emailVerified = false;
        private String emailVerificationCodeHash;
        private Instant emailVerificationCodeExpiresAt;
        private String passwordResetCodeHash;
        private Instant passwordResetCodeExpiresAt;
        private UserRole role = UserRole.ROLE_CUSTOMER;
        private boolean enabled = true;
        private boolean accountLocked = false;
        private int failedLoginAttempts = 0;

        public Builder email(String email) {
            this.email = email;
            return this;
        }

        public Builder passwordHash(String passwordHash) {
            this.passwordHash = passwordHash;
            return this;
        }

        public Builder fullName(String fullName) {
            this.fullName = fullName;
            return this;
        }

        public Builder phoneNumber(String phoneNumber) {
            this.phoneNumber = phoneNumber;
            return this;
        }

        public Builder username(String username) {
            this.username = username;
            return this;
        }

        public Builder address(String address) {
            this.address = address;
            return this;
        }

        public Builder dateOfBirth(java.time.LocalDate dateOfBirth) {
            this.dateOfBirth = dateOfBirth;
            return this;
        }

        public Builder emailVerified(boolean emailVerified) {
            this.emailVerified = emailVerified;
            return this;
        }

        public Builder emailVerificationCodeHash(String emailVerificationCodeHash) {
            this.emailVerificationCodeHash = emailVerificationCodeHash;
            return this;
        }

        public Builder emailVerificationCodeExpiresAt(Instant emailVerificationCodeExpiresAt) {
            this.emailVerificationCodeExpiresAt = emailVerificationCodeExpiresAt;
            return this;
        }

        public Builder passwordResetCodeHash(String passwordResetCodeHash) {
            this.passwordResetCodeHash = passwordResetCodeHash;
            return this;
        }

        public Builder passwordResetCodeExpiresAt(Instant passwordResetCodeExpiresAt) {
            this.passwordResetCodeExpiresAt = passwordResetCodeExpiresAt;
            return this;
        }

        public Builder role(UserRole role) {
            this.role = role;
            return this;
        }

        public Builder enabled(boolean enabled) {
            this.enabled = enabled;
            return this;
        }

        public Builder accountLocked(boolean accountLocked) {
            this.accountLocked = accountLocked;
            return this;
        }

        public Builder failedLoginAttempts(int failedLoginAttempts) {
            this.failedLoginAttempts = failedLoginAttempts;
            return this;
        }

        public User build() {
            return new User(this);
        }
    }
}