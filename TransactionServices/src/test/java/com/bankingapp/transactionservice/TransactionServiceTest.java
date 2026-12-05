package com.bankingapp.transactionservice;

import com.bankingapp.transactionservice.client.AccountDto;
import com.bankingapp.transactionservice.client.AccountServiceClient;
import com.bankingapp.transactionservice.client.UserDto;
import com.bankingapp.transactionservice.client.UserServiceClient;
import com.bankingapp.transactionservice.dto.*;
import com.bankingapp.transactionservice.entity.Transaction;
import com.bankingapp.transactionservice.entity.TransactionStatus;
import com.bankingapp.transactionservice.entity.TransactionType;
import com.bankingapp.transactionservice.exception.InsufficientFundsException;
import com.bankingapp.transactionservice.exception.InvalidAccountException;
import com.bankingapp.transactionservice.exception.ResourceNotFoundException;
import com.bankingapp.transactionservice.messaging.TransactionEventPublisher;
import com.bankingapp.transactionservice.repository.TransactionRepository;
import com.bankingapp.transactionservice.service.TransactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock TransactionRepository transactionRepository;
    @Mock AccountServiceClient accountServiceClient;
    @Mock UserServiceClient userServiceClient;
    @Mock TransactionEventPublisher eventPublisher;

    @InjectMocks TransactionService transactionService;

    private UUID userId;
    private UUID accountId;
    private UUID otherAccountId;
    private AccountDto activeAccount;
    private AccountDto frozenAccount;
    private UserDto userDto;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        accountId = UUID.randomUUID();
        otherAccountId = UUID.randomUUID();

        activeAccount = new AccountDto(accountId, userId, "ACC001", "SAVINGS", "ACTIVE",
                BigDecimal.valueOf(1000), "USD");
        frozenAccount = new AccountDto(accountId, userId, "ACC001", "SAVINGS", "FROZEN",
                BigDecimal.valueOf(1000), "USD");
        userDto = new UserDto(userId, "user@example.com", "Test User", "+1234567890");
    }

    private Transaction savedTx(TransactionType type, UUID source, UUID target, String desc) {
        return Transaction.builder()
                .type(type)
                .status(TransactionStatus.COMPLETED)
                .sourceAccountId(source)
                .targetAccountId(target)
                .amount(BigDecimal.valueOf(100))
                .currency("USD")
                .description(desc)
                .build();
    }

    // ── deposit ──────────────────────────────────────────────────────────────

    @Test
    void deposit_wrongOwner_throwsInvalidAccountException() {
        AccountDto notOwned = new AccountDto(accountId, UUID.randomUUID(), "ACC001",
                "SAVINGS", "ACTIVE", BigDecimal.valueOf(1000), "USD");
        when(accountServiceClient.getAccountByNumber("ACC001")).thenReturn(notOwned);

        assertThatThrownBy(() -> transactionService.deposit(
                new DepositRequest("ACC001", BigDecimal.valueOf(100), "USD", null), userId))
                .isInstanceOf(InvalidAccountException.class);
    }

    @Test
    void deposit_frozenAccount_throwsInvalidAccountException() {
        when(accountServiceClient.getAccountByNumber("ACC001")).thenReturn(frozenAccount);

        assertThatThrownBy(() -> transactionService.deposit(
                new DepositRequest("ACC001", BigDecimal.valueOf(100), "USD", null), userId))
                .isInstanceOf(InvalidAccountException.class);
    }

    @Test
    void deposit_success_updatesBalanceAndPublishesEvent() {
        when(accountServiceClient.getAccountByNumber("ACC001")).thenReturn(activeAccount);
        when(transactionRepository.save(any())).thenReturn(
                savedTx(TransactionType.DEPOSIT, null, accountId, "salary"));
        when(userServiceClient.getUserById(userId)).thenReturn(userDto);

        TransactionResponse result = transactionService.deposit(
                new DepositRequest("ACC001", BigDecimal.valueOf(100), "USD", "salary"), userId);

        assertThat(result.type()).isEqualTo("DEPOSIT");
        verify(accountServiceClient).updateBalance(accountId, BigDecimal.valueOf(100));
        verify(eventPublisher).publish(any());
    }

    @Test
    void deposit_nullDescription_defaultsToDeposit() {
        when(accountServiceClient.getAccountByNumber("ACC001")).thenReturn(activeAccount);
        when(transactionRepository.save(any())).thenReturn(
                savedTx(TransactionType.DEPOSIT, null, accountId, "Deposit"));
        when(userServiceClient.getUserById(userId)).thenReturn(userDto);

        TransactionResponse result = transactionService.deposit(
                new DepositRequest("ACC001", BigDecimal.valueOf(100), "USD", null), userId);

        assertThat(result.description()).isEqualTo("Deposit");
    }

    @Test
    void deposit_eventPublishFails_doesNotRollback() {
        when(accountServiceClient.getAccountByNumber("ACC001")).thenReturn(activeAccount);
        when(transactionRepository.save(any())).thenReturn(
                savedTx(TransactionType.DEPOSIT, null, accountId, "Deposit"));
        when(userServiceClient.getUserById(userId)).thenThrow(new RuntimeException("down"));

        TransactionResponse result = transactionService.deposit(
                new DepositRequest("ACC001", BigDecimal.valueOf(100), "USD", null), userId);

        assertThat(result).isNotNull();
        verify(eventPublisher, never()).publish(any());
    }

    // ── withdraw ─────────────────────────────────────────────────────────────

    @Test
    void withdraw_wrongOwner_throwsInvalidAccountException() {
        AccountDto notOwned = new AccountDto(accountId, UUID.randomUUID(), "ACC001",
                "SAVINGS", "ACTIVE", BigDecimal.valueOf(1000), "USD");
        when(accountServiceClient.getAccountByNumber("ACC001")).thenReturn(notOwned);

        assertThatThrownBy(() -> transactionService.withdraw(
                new WithdrawRequest("ACC001", BigDecimal.valueOf(100), "USD", null), userId))
                .isInstanceOf(InvalidAccountException.class);
    }

    @Test
    void withdraw_frozenAccount_throwsInvalidAccountException() {
        when(accountServiceClient.getAccountByNumber("ACC001")).thenReturn(frozenAccount);

        assertThatThrownBy(() -> transactionService.withdraw(
                new WithdrawRequest("ACC001", BigDecimal.valueOf(100), "USD", null), userId))
                .isInstanceOf(InvalidAccountException.class);
    }

    @Test
    void withdraw_insufficientFunds_throwsInsufficientFundsException() {
        when(accountServiceClient.getAccountByNumber("ACC001")).thenReturn(activeAccount);

        assertThatThrownBy(() -> transactionService.withdraw(
                new WithdrawRequest("ACC001", BigDecimal.valueOf(2000), "USD", null), userId))
                .isInstanceOf(InsufficientFundsException.class);
    }

    @Test
    void withdraw_exactBalance_succeeds() {
        when(accountServiceClient.getAccountByNumber("ACC001")).thenReturn(activeAccount);
        when(transactionRepository.save(any())).thenReturn(
                savedTx(TransactionType.WITHDRAWAL, accountId, null, "Withdrawal"));
        when(userServiceClient.getUserById(userId)).thenReturn(userDto);

        TransactionResponse result = transactionService.withdraw(
                new WithdrawRequest("ACC001", BigDecimal.valueOf(1000), "USD", null), userId);

        assertThat(result.type()).isEqualTo("WITHDRAWAL");
        verify(accountServiceClient).updateBalance(accountId, BigDecimal.valueOf(1000).negate());
    }

    @Test
    void withdraw_success_debitsAndPublishesEvent() {
        when(accountServiceClient.getAccountByNumber("ACC001")).thenReturn(activeAccount);
        when(transactionRepository.save(any())).thenReturn(
                savedTx(TransactionType.WITHDRAWAL, accountId, null, "rent"));
        when(userServiceClient.getUserById(userId)).thenReturn(userDto);

        TransactionResponse result = transactionService.withdraw(
                new WithdrawRequest("ACC001", BigDecimal.valueOf(200), "USD", "rent"), userId);

        assertThat(result.type()).isEqualTo("WITHDRAWAL");
        verify(accountServiceClient).updateBalance(accountId, BigDecimal.valueOf(200).negate());
        verify(eventPublisher).publish(any());
    }

    // ── transfer ─────────────────────────────────────────────────────────────

    @Test
    void transfer_sameAccount_throwsInvalidAccountException() {
        AccountDto target = new AccountDto(accountId, userId, "ACC001", "SAVINGS", "ACTIVE",
                BigDecimal.valueOf(500), "USD");
        when(accountServiceClient.getAccountByNumber("ACC001"))
                .thenReturn(activeAccount).thenReturn(target);

        assertThatThrownBy(() -> transactionService.transfer(
                new TransferRequest("ACC001", "ACC001", BigDecimal.valueOf(100), "USD", null), userId))
                .isInstanceOf(InvalidAccountException.class);
    }

    @Test
    void transfer_sourceNotOwned_throwsInvalidAccountException() {
        AccountDto notOwned = new AccountDto(accountId, UUID.randomUUID(), "ACC001",
                "SAVINGS", "ACTIVE", BigDecimal.valueOf(1000), "USD");
        AccountDto target = new AccountDto(otherAccountId, UUID.randomUUID(), "ACC002",
                "SAVINGS", "ACTIVE", BigDecimal.valueOf(500), "USD");
        when(accountServiceClient.getAccountByNumber("ACC001")).thenReturn(notOwned);
        when(accountServiceClient.getAccountByNumber("ACC002")).thenReturn(target);

        assertThatThrownBy(() -> transactionService.transfer(
                new TransferRequest("ACC001", "ACC002", BigDecimal.valueOf(100), "USD", null), userId))
                .isInstanceOf(InvalidAccountException.class);
    }

    @Test
    void transfer_insufficientFunds_throwsInsufficientFundsException() {
        AccountDto target = new AccountDto(otherAccountId, UUID.randomUUID(), "ACC002",
                "SAVINGS", "ACTIVE", BigDecimal.valueOf(500), "USD");
        when(accountServiceClient.getAccountByNumber("ACC001")).thenReturn(activeAccount);
        when(accountServiceClient.getAccountByNumber("ACC002")).thenReturn(target);

        assertThatThrownBy(() -> transactionService.transfer(
                new TransferRequest("ACC001", "ACC002", BigDecimal.valueOf(5000), "USD", null), userId))
                .isInstanceOf(InsufficientFundsException.class);
    }

    @Test
    void transfer_targetFrozen_throwsInvalidAccountException() {
        AccountDto frozenTarget = new AccountDto(otherAccountId, UUID.randomUUID(), "ACC002",
                "SAVINGS", "FROZEN", BigDecimal.valueOf(500), "USD");
        when(accountServiceClient.getAccountByNumber("ACC001")).thenReturn(activeAccount);
        when(accountServiceClient.getAccountByNumber("ACC002")).thenReturn(frozenTarget);

        assertThatThrownBy(() -> transactionService.transfer(
                new TransferRequest("ACC001", "ACC002", BigDecimal.valueOf(100), "USD", null), userId))
                .isInstanceOf(InvalidAccountException.class);
    }

    @Test
    void transfer_success_debitsSourceCreditTargetPublishesEvent() {
        AccountDto target = new AccountDto(otherAccountId, UUID.randomUUID(), "ACC002",
                "SAVINGS", "ACTIVE", BigDecimal.valueOf(500), "USD");
        when(accountServiceClient.getAccountByNumber("ACC001")).thenReturn(activeAccount);
        when(accountServiceClient.getAccountByNumber("ACC002")).thenReturn(target);
        when(transactionRepository.save(any())).thenReturn(
                savedTx(TransactionType.TRANSFER, accountId, otherAccountId, "Transfer"));
        when(userServiceClient.getUserById(userId)).thenReturn(userDto);

        TransactionResponse result = transactionService.transfer(
                new TransferRequest("ACC001", "ACC002", BigDecimal.valueOf(100), "USD", null), userId);

        assertThat(result.type()).isEqualTo("TRANSFER");
        verify(accountServiceClient).updateBalance(accountId, BigDecimal.valueOf(100).negate());
        verify(accountServiceClient).updateBalance(otherAccountId, BigDecimal.valueOf(100));
        verify(eventPublisher).publish(any());
    }

    // ── queries ───────────────────────────────────────────────────────────────

    @Test
    void getMyTransactions_returnsMappedList() {
        AccountDto acc = new AccountDto(accountId, userId, "ACC001", "SAVINGS", "ACTIVE",
                BigDecimal.valueOf(1000), "USD");
        Transaction tx = savedTx(TransactionType.DEPOSIT, null, accountId, "Deposit");
        when(accountServiceClient.getAccountsByUserId(userId)).thenReturn(List.of(acc));
        when(transactionRepository.findAllByAccountIds(List.of(accountId))).thenReturn(List.of(tx));

        List<TransactionResponse> result = transactionService.getMyTransactions(userId);

        assertThat(result).hasSize(1);
    }

    @Test
    void getMyTransaction_notBelongingToUser_throwsResourceNotFoundException() {
        UUID txId = UUID.randomUUID();
        Transaction tx = savedTx(TransactionType.DEPOSIT, null, otherAccountId, "Deposit");
        when(transactionRepository.findById(txId)).thenReturn(Optional.of(tx));
        when(accountServiceClient.getAccountsByUserId(userId)).thenReturn(List.of(activeAccount));

        assertThatThrownBy(() -> transactionService.getMyTransaction(txId, userId))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getMyTransaction_notFound_throwsResourceNotFoundException() {
        UUID txId = UUID.randomUUID();
        when(transactionRepository.findById(txId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> transactionService.getMyTransaction(txId, userId))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getTransactionById_notFound_throwsResourceNotFoundException() {
        UUID txId = UUID.randomUUID();
        when(transactionRepository.findById(txId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> transactionService.getTransactionById(txId))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
