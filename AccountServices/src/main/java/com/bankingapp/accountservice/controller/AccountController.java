package com.bankingapp.accountservice.controller;

import com.bankingapp.accountservice.dto.AccountResponse;
import com.bankingapp.accountservice.dto.OpenAccountRequest;
import com.bankingapp.accountservice.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    private UUID authenticatedUserId() {
        return UUID.fromString((String) SecurityContextHolder.getContext().getAuthentication().getPrincipal());
    }

    @PostMapping
    public ResponseEntity<AccountResponse> openAccount(@Valid @RequestBody OpenAccountRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(accountService.openAccount(request, authenticatedUserId()));
    }

    @GetMapping
    public ResponseEntity<List<AccountResponse>> getMyAccounts() {
        return ResponseEntity.ok(accountService.getMyAccounts(authenticatedUserId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountResponse> getMyAccount(@PathVariable UUID id) {
        return ResponseEntity.ok(accountService.getMyAccount(id, authenticatedUserId()));
    }
}
