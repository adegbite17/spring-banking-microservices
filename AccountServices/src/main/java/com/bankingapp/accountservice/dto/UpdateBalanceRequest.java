package com.bankingapp.accountservice.dto;

import java.math.BigDecimal;

public record UpdateBalanceRequest(BigDecimal amount) {}
