package com.bankingapp.transactionservice.client;

import java.math.BigDecimal;

public record UpdateBalanceRequest(BigDecimal amount) {}
