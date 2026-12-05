package com.bankingapp.transactionservice.exception;

public class InvalidAccountException extends RuntimeException {
    public InvalidAccountException(String message) { super(message); }
}
