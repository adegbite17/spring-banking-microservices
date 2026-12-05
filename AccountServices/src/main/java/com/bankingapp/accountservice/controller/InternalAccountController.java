package com.bankingapp.accountservice.controller;

import com.bankingapp.accountservice.dto.AccountResponse;
import com.bankingapp.accountservice.service.AccountService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.bankingapp.accountservice.dto.UpdateBalanceRequest;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/internal/accounts")
public class InternalAccountController {

    private final AccountService accountService;
    private final String internalSecret;

    public InternalAccountController(AccountService accountService,
                                     @Value("${internal.secret}") String internalSecret) {
        this.accountService = accountService;
        this.internalSecret = internalSecret;
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountResponse> getById(@PathVariable UUID id,
                                                   @RequestHeader("X-Internal-Secret") String secret) {
        validateSecret(secret);
        return ResponseEntity.ok(accountService.getAccountById(id));
    }

    @GetMapping("/by-number/{accountNumber}")
    public ResponseEntity<AccountResponse> getByNumber(@PathVariable String accountNumber,
                                                       @RequestHeader("X-Internal-Secret") String secret) {
        validateSecret(secret);
        return ResponseEntity.ok(accountService.getAccountByNumber(accountNumber));
    }

    @GetMapping("/by-user/{userId}")
    public ResponseEntity<List<AccountResponse>> getByUserId(@PathVariable UUID userId,
                                                             @RequestHeader("X-Internal-Secret") String secret) {
        validateSecret(secret);
        return ResponseEntity.ok(accountService.getMyAccounts(userId));
    }

    @PatchMapping("/{id}/balance")
    public ResponseEntity<Void> updateBalance(@PathVariable UUID id,
                                              @RequestHeader("X-Internal-Secret") String secret,
                                              @RequestBody UpdateBalanceRequest request) {
        validateSecret(secret);
        accountService.updateBalance(id, request.amount());
        return ResponseEntity.noContent().build();
    }

    private void validateSecret(String secret) {
        if (!internalSecret.equals(secret)) {
            throw new org.springframework.security.access.AccessDeniedException("invalid internal secret");
        }
    }
}
