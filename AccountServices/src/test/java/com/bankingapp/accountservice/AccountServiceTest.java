package com.bankingapp.accountservice;

import com.bankingapp.accountservice.client.UserDto;
import com.bankingapp.accountservice.client.UserServiceClient;
import com.bankingapp.accountservice.dto.AccountResponse;
import com.bankingapp.accountservice.dto.OpenAccountRequest;
import com.bankingapp.accountservice.dto.UpdateAccountStatusRequest;
import com.bankingapp.accountservice.entity.Account;
import com.bankingapp.accountservice.entity.AccountStatus;
import com.bankingapp.accountservice.entity.AccountType;
import com.bankingapp.accountservice.exception.ResourceNotFoundException;
import com.bankingapp.accountservice.messaging.AccountEventPublisher;
import com.bankingapp.accountservice.repository.AccountRepository;
import com.bankingapp.accountservice.service.AccountService;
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
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock AccountRepository accountRepository;
    @Mock UserServiceClient userServiceClient;
    @Mock AccountEventPublisher eventPublisher;

    @InjectMocks AccountService accountService;

    private UUID userId;
    private UUID accountId;
    private Account account;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        accountId = UUID.randomUUID();
        account = Account.builder()
                .userId(userId)
                .accountNumber("1234567890")
                .type(AccountType.SAVINGS)
                .status(AccountStatus.ACTIVE)
                .balance(BigDecimal.valueOf(1000))
                .currency("USD")
                .build();
    }

    @Test
    void openAccount_success_savesAndPublishesEvent() {
        when(accountRepository.existsByAccountNumber(anyString())).thenReturn(false);
        when(accountRepository.save(any())).thenReturn(account);
        when(userServiceClient.getUserById(userId))
                .thenReturn(new UserDto(userId, "u@example.com", "User", "+1"));

        AccountResponse result = accountService.openAccount(
                new OpenAccountRequest(AccountType.SAVINGS, "USD"), userId);

        assertThat(result.type()).isEqualTo("SAVINGS");
        verify(eventPublisher).publish(any());
    }

    @Test
    void openAccount_eventPublishFails_doesNotRollback() {
        when(accountRepository.existsByAccountNumber(anyString())).thenReturn(false);
        when(accountRepository.save(any())).thenReturn(account);
        when(userServiceClient.getUserById(userId)).thenThrow(new RuntimeException("down"));

        AccountResponse result = accountService.openAccount(
                new OpenAccountRequest(AccountType.SAVINGS, "USD"), userId);

        assertThat(result).isNotNull();
        verify(eventPublisher, never()).publish(any());
    }

    @Test
    void getMyAccounts_returnsMappedList() {
        when(accountRepository.findAllByUserId(userId)).thenReturn(List.of(account));
        List<AccountResponse> result = accountService.getMyAccounts(userId);
        assertThat(result).hasSize(1);
        assertThat(result.get(0).accountNumber()).isEqualTo("1234567890");
    }

    @Test
    void getMyAccount_notFound_throwsResourceNotFoundException() {
        when(accountRepository.findByIdAndUserId(any(), any())).thenReturn(Optional.empty());
        assertThatThrownBy(() -> accountService.getMyAccount(accountId, userId))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateBalance_deposit_addsAmount() {
        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));
        when(accountRepository.save(any())).thenReturn(account);

        accountService.updateBalance(accountId, BigDecimal.valueOf(500));

        assertThat(account.getBalance()).isEqualByComparingTo("1500");
    }

    @Test
    void updateBalance_withdrawal_subtractsAmount() {
        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));
        when(accountRepository.save(any())).thenReturn(account);

        accountService.updateBalance(accountId, BigDecimal.valueOf(-200));

        assertThat(account.getBalance()).isEqualByComparingTo("800");
    }

    @Test
    void updateBalance_notFound_throwsResourceNotFoundException() {
        when(accountRepository.findById(any())).thenReturn(Optional.empty());
        assertThatThrownBy(() -> accountService.updateBalance(accountId, BigDecimal.TEN))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateStatus_changesStatusAndPublishesEvent() {
        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));
        when(accountRepository.save(any())).thenReturn(account);
        when(userServiceClient.getUserById(userId))
                .thenReturn(new UserDto(userId, "u@example.com", "User", "+1"));

        AccountResponse result = accountService.updateStatus(accountId,
                new UpdateAccountStatusRequest(AccountStatus.FROZEN));

        assertThat(account.getStatus()).isEqualTo(AccountStatus.FROZEN);
        verify(eventPublisher).publish(any());
    }

    @Test
    void getAccountByNumber_notFound_throwsResourceNotFoundException() {
        when(accountRepository.findByAccountNumber(anyString())).thenReturn(Optional.empty());
        assertThatThrownBy(() -> accountService.getAccountByNumber("9999999999"))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
