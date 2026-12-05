package com.bankingapp.transactionservice.client;

import java.util.UUID;

public record UserDto(UUID id, String email, String fullName, String phoneNumber) {}
