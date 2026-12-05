package com.bankingapp.transactionservice.service;

import com.bankingapp.transactionservice.client.AccountDto;
import com.bankingapp.transactionservice.client.AccountServiceClient;
import com.bankingapp.transactionservice.client.UserDto;
import com.bankingapp.transactionservice.client.UserServiceClient;
import com.bankingapp.transactionservice.dto.*;
import com.bankingapp.transactionservice.entity.Transaction;
import com.bankingapp.transactionservice.entity.TransactionType;
import com.bankingapp.transactionservice.exception.InsufficientFundsException;
import com.bankingapp.transactionservice.exception.InvalidAccountException;
import com.bankingapp.transactionservice.exception.ResourceNotFoundException;
import com.bankingapp.transactionservice.messaging.TransactionEventPublisher;
import com.bankingapp.transactionservice.messaging.event.TransactionEvent;
import com.bankingapp.transactionservice.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class TransactionService {

    private static final Logger log = LoggerFactory.getLogger(TransactionService.class);

    private final TransactionRepository transactionRepository;
    private final AccountServiceClient accountServiceClient;
    private final UserServiceClient userServiceClient;
    private final TransactionEventPublisher eventPublisher;

    public TransactionService(TransactionRepository transactionRepository,
                              AccountServiceClient accountServiceClient,
                              UserServiceClient userServiceClient,
                              TransactionEventPublisher eventPublisher) {
        this.transactionRepository = transactionRepository;
        this.accountServiceClient = accountServiceClient;
        this.userServiceClient = userServiceClient;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public TransactionResponse deposit(DepositRequest request, UUID userId) {
        AccountDto target = accountServiceClient.getAccountByNumber(request.targetAccountNumber());
        validateOwnership(target, userId);
        validateActive(target, "target");
        accountServiceClient.updateBalance(target.id(), request.amount());
        Transaction saved = transactionRepository.save(Transaction.builder()
                .type(TransactionType.DEPOSIT)
                .targetAccountId(target.id())
                .amount(request.amount())
                .currency(request.currency())
                .description(request.description() != null ? request.description() : "Deposit")
                .build());
        log.info("deposit completed, txId={}, accountId={}, amount={}", saved.getId(), target.id(), request.amount());
        publishTransactionEvent("DEPOSIT", userId, target.accountNumber(), request.amount(), request.currency(), saved.getDescription());
        return TransactionResponse.from(saved);
    }

    @Transactional
    public TransactionResponse withdraw(WithdrawRequest request, UUID userId) {
        AccountDto source = accountServiceClient.getAccountByNumber(request.sourceAccountNumber());
        validateOwnership(source, userId);
        validateActive(source, "source");
        validateSufficientBalance(source, request.amount());
        accountServiceClient.updateBalance(source.id(), request.amount().negate());
        Transaction saved = transactionRepository.save(Transaction.builder()
                .type(TransactionType.WITHDRAWAL)
                .sourceAccountId(source.id())
                .amount(request.amount())
                .currency(request.currency())
                .description(request.description() != null ? request.description() : "Withdrawal")
                .build());
        log.info("withdrawal completed, txId={}, accountId={}, amount={}", saved.getId(), source.id(), request.amount());
        publishTransactionEvent("WITHDRAWAL", userId, source.accountNumber(), request.amount(), request.currency(), saved.getDescription());
        return TransactionResponse.from(saved);
    }

    @Transactional
    public TransactionResponse transfer(TransferRequest request, UUID userId) {
        AccountDto source = accountServiceClient.getAccountByNumber(request.sourceAccountNumber());
        AccountDto target = accountServiceClient.getAccountByNumber(request.targetAccountNumber());
        validateOwnership(source, userId);
        validateActive(source, "source");
        validateActive(target, "target");
        validateSufficientBalance(source, request.amount());
        if (source.id().equals(target.id())) {
            throw new InvalidAccountException("cannot transfer to the same account");
        }
        accountServiceClient.updateBalance(source.id(), request.amount().negate());
        accountServiceClient.updateBalance(target.id(), request.amount());
        Transaction saved = transactionRepository.save(Transaction.builder()
                .type(TransactionType.TRANSFER)
                .sourceAccountId(source.id())
                .targetAccountId(target.id())
                .amount(request.amount())
                .currency(request.currency())
                .description(request.description() != null ? request.description() : "Transfer")
                .build());
        log.info("transfer completed, txId={}, from={}, to={}, amount={}", saved.getId(), source.id(), target.id(), request.amount());
        publishTransactionEvent("TRANSFER", userId, source.accountNumber(), request.amount(), request.currency(), saved.getDescription());
        return TransactionResponse.from(saved);
    }

    public List<TransactionResponse> getMyTransactions(UUID userId) {
        List<UUID> accountIds = accountServiceClient.getAccountsByUserId(userId)
                .stream().map(AccountDto::id).toList();
        return transactionRepository.findAllByAccountIds(accountIds).stream()
                .map(TransactionResponse::from).toList();
    }

    public TransactionResponse getMyTransaction(UUID txId, UUID userId) {
        Transaction tx = findOrThrow(txId);
        List<UUID> accountIds = accountServiceClient.getAccountsByUserId(userId)
                .stream().map(AccountDto::id).toList();
        if (!accountIds.contains(tx.getSourceAccountId()) && !accountIds.contains(tx.getTargetAccountId())) {
            throw new ResourceNotFoundException("transaction not found");
        }
        return TransactionResponse.from(tx);
    }

    public List<TransactionResponse> getAllTransactions() {
        return transactionRepository.findAll().stream().map(TransactionResponse::from).toList();
    }

    public TransactionResponse getTransactionById(UUID txId) {
        return TransactionResponse.from(findOrThrow(txId));
    }

    private void publishTransactionEvent(String type, UUID userId, String accountNumber,
                                         BigDecimal amount, String currency, String description) {
        try {
            UserDto user = userServiceClient.getUserById(userId);
            eventPublisher.publish(new TransactionEvent(
                    type, userId, user.email(), user.phoneNumber(),
                    accountNumber, amount, currency, description));
        } catch (Exception e) {
            log.error("failed to fetch user for event publishing, userId={}, reason={}", userId, e.getMessage());
        }
    }

    private void validateOwnership(AccountDto account, UUID userId) {
        if (!account.userId().equals(userId)) {
            throw new InvalidAccountException("account does not belong to the authenticated user");
        }
    }

    private void validateActive(AccountDto account, String role) {
        if (!"ACTIVE".equals(account.status())) {
            throw new InvalidAccountException(role + " account is not active");
        }
    }

    private void validateSufficientBalance(AccountDto account, BigDecimal amount) {
        if (account.balance().compareTo(amount) < 0) {
            throw new InsufficientFundsException("insufficient funds in account");
        }
    }

    private Transaction findOrThrow(UUID id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("transaction not found"));
    }
}
