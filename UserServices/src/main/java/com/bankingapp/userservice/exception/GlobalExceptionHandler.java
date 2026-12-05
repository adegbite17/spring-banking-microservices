package com.bankingapp.userservice.exception;

import jakarta.persistence.OptimisticLockException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        // Field level validation messages are safe to return since they only
        // describe format rules, they never include the submitted values
        List<String> details = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .toList();

        ErrorResponse body = new ErrorResponse(
                Instant.now(), 400, "validation failed",
                "one or more fields are invalid", details
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ErrorResponse> handleDuplicate(DuplicateResourceException ex) {
        ErrorResponse body = new ErrorResponse(
                Instant.now(), 409, "conflict", ex.getMessage(), List.of()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }

    @ExceptionHandler({InvalidCredentialsException.class, BadCredentialsException.class})
    public ResponseEntity<ErrorResponse> handleBadCredentials(RuntimeException ex) {
        // Deliberately generic, do not reveal whether the email exists
        ErrorResponse body = new ErrorResponse(
                Instant.now(), 401, "unauthorized", "invalid email or password", List.of()
        );
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(body);
    }

    @ExceptionHandler(AccountLockedException.class)
    public ResponseEntity<ErrorResponse> handleLocked(AccountLockedException ex) {
        ErrorResponse body = new ErrorResponse(
                Instant.now(), 423, "locked",
                "this account is temporarily locked, try again later", List.of()
        );
        return ResponseEntity.status(HttpStatus.LOCKED).body(body);
    }

    @ExceptionHandler(OptimisticLockException.class)
    public ResponseEntity<ErrorResponse> handleOptimisticLock(OptimisticLockException ex) {
        ErrorResponse body = new ErrorResponse(
                Instant.now(), 409, "conflict",
                "this record was changed by another request, please retry", List.of()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }

    // Catch all. This is the most important handler in the file, it is what
    // stops raw exception messages, stack traces and SQL error text from
    // ever reaching a client response. A correlation id is logged server
    // side only, and shown to the caller so support staff can locate it
    // in the logs without exposing anything internal.
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex) {
        String correlationId = UUID.randomUUID().toString();
        log.error("unhandled exception, correlationId={}", correlationId, ex);

        ErrorResponse body = new ErrorResponse(
                Instant.now(), 500, "internal error",
                "something went wrong, reference " + correlationId, List.of()
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }

    @ExceptionHandler(EmailNotVerifiedException.class)
    public ResponseEntity<ErrorResponse> handleEmailNotVerified(
            EmailNotVerifiedException ex) {

        ErrorResponse body = new ErrorResponse(
                Instant.now(),
                403,
                "email not verified",
                "please verify your email before logging in",
                List.of()
        );

        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex) {
        ErrorResponse body = new ErrorResponse(
                Instant.now(), 404, "not found", ex.getMessage(), List.of()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    @ExceptionHandler(InvalidVerificationCodeException.class)
    public ResponseEntity<ErrorResponse> handleInvalidCode(InvalidVerificationCodeException ex) {
        ErrorResponse body = new ErrorResponse(
                Instant.now(), 400, "bad request", "invalid or expired code", List.of()
        );
        return ResponseEntity.badRequest().body(body);
    }
}
