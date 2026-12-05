package com.bankingapp.userservice.exception;

// Thrown whether the email does not exist or the password does not match.
// The controller must always translate this into the same generic message
// so the endpoint cannot be used to discover which emails are registered.
public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException(String message) {
        super(message);
    }
}
