package com.bankingapp.accountservice.service;

import com.bankingapp.accountservice.client.UserDto;
import com.bankingapp.accountservice.client.UserServiceClient;
import com.bankingapp.accountservice.dto.AccountResponse;
import com.bankingapp.accountservice.dto.OpenAccountRequest;
import com.bankingapp.accountservice.dto.UpdateAccountStatusRequest;
import com.bankingapp.accountservice.entity.Account;
import com.bankingapp.accountservice.exception.ResourceNotFoundException;
import com.bankingapp.accountservice.messaging.AccountEventPublisher;
import com.bankingapp.accountservice.messaging.event.AccountEvent;
import com.bankingapp.accountservice.repository.AccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class AccountService {

    private static final Logger log = LoggerFactory.getLogger(AccountService.class);

    private final AccountRepository accountRepository;
    private final UserServiceClient userServiceClient;
    private final AccountEventPublisher eventPublisher;

    public AccountService(AccountRepository accountRepository,
                          UserServiceClient userServiceClient,
                          AccountEventPublisher eventPublisher) {
        this.accountRepository = accountRepository;
        this.userServiceClient = userServiceClient;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public AccountResponse openAccount(OpenAccountRequest request, UUID userId) {
        Account account = Account.builder()
                .userId(userId)
                .accountNumber(generateUniqueAccountNumber())
                .type(request.type())
                .currency(request.currency())
                .build();
        Account saved = accountRepository.save(account);
        log.info("account opened, accountId={}, userId={}", saved.getId(), userId);
        try {
            UserDto user = userServiceClient.getUserById(userId);
            eventPublisher.publish(new AccountEvent("ACCOUNT_OPENED", userId,
                    user.email(), user.phoneNumber(),
                    saved.getAccountNumber(), saved.getType().name(), saved.getStatus().name()));
        } catch (Exception e) {
            log.error("failed to publish account opened event, userId={}, reason={}", userId, e.getMessage());
        }
        return AccountResponse.from(saved);
    }

    public AccountResponse getAccountByNumber(String accountNumber) {
        return AccountResponse.from(
                accountRepository.findByAccountNumber(accountNumber)
                        .orElseThrow(() -> new ResourceNotFoundException("account not found"))
        );
    }

    @Transactional
    public void updateBalance(UUID accountId, BigDecimal amount) {
        Account account = findOrThrow(accountId);
        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);
        log.info("balance updated, accountId={}, delta={}", accountId, amount);
    }

    public List<AccountResponse> getMyAccounts(UUID userId) {
        return accountRepository.findAllByUserId(userId).stream()
                .map(AccountResponse::from).toList();
    }

    public AccountResponse getMyAccount(UUID accountId, UUID userId) {
        return AccountResponse.from(
                accountRepository.findByIdAndUserId(accountId, userId)
                        .orElseThrow(() -> new ResourceNotFoundException("account not found"))
        );
    }

    public List<AccountResponse> getAllAccounts() {
        return accountRepository.findAll().stream()
                .map(AccountResponse::from).toList();
    }

    public AccountResponse getAccountById(UUID accountId) {
        return AccountResponse.from(findOrThrow(accountId));
    }

    @Transactional
    public AccountResponse updateStatus(UUID accountId, UpdateAccountStatusRequest request) {
        Account account = findOrThrow(accountId);
        account.setStatus(request.status());
        log.info("account status changed to {}, accountId={}", request.status(), accountId);
        Account saved = accountRepository.save(account);
        try {
            UserDto user = userServiceClient.getUserById(saved.getUserId());
            eventPublisher.publish(new AccountEvent("ACCOUNT_STATUS_CHANGED", saved.getUserId(),
                    user.email(), user.phoneNumber(),
                    saved.getAccountNumber(), saved.getType().name(), saved.getStatus().name()));
        } catch (Exception e) {
            log.error("failed to publish account status event, accountId={}, reason={}", accountId, e.getMessage());
        }
        return AccountResponse.from(saved);
    }

    private Account findOrThrow(UUID id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("account not found"));
    }

    private String generateUniqueAccountNumber() {
        String number;
        do {
            number = String.valueOf(ThreadLocalRandom.current().nextLong(1_000_000_000L, 10_000_000_000L));
        } while (accountRepository.existsByAccountNumber(number));
        return number;
    }
}
