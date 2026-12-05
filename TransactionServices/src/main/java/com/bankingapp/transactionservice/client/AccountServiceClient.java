package com.bankingapp.transactionservice.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Component
public class AccountServiceClient {

    private static final String INTERNAL_HEADER = "X-Internal-Secret";

    private final RestClient restClient;
    private final String internalSecret;

    public AccountServiceClient(
            @Value("${account-service.url}") String accountServiceUrl,
            @Value("${internal.secret}") String internalSecret) {
        this.restClient = RestClient.builder()
                .baseUrl(accountServiceUrl)
                .build();
        this.internalSecret = internalSecret;
    }

    public AccountDto getAccountById(UUID accountId) {
        return restClient.get()
                .uri("/internal/accounts/{id}", accountId)
                .header(INTERNAL_HEADER, internalSecret)
                .retrieve()
                .body(AccountDto.class);
    }

    public AccountDto getAccountByNumber(String accountNumber) {
        return restClient.get()
                .uri("/internal/accounts/by-number/{number}", accountNumber)
                .header(INTERNAL_HEADER, internalSecret)
                .retrieve()
                .body(AccountDto.class);
    }

    public List<AccountDto> getAccountsByUserId(UUID userId) {
        return restClient.get()
                .uri("/internal/accounts/by-user/{userId}", userId)
                .header(INTERNAL_HEADER, internalSecret)
                .retrieve()
                .body(new ParameterizedTypeReference<List<AccountDto>>() {});
    }

    public void updateBalance(UUID accountId, BigDecimal amount) {
        restClient.patch()
                .uri("/internal/accounts/{id}/balance", accountId)
                .header(INTERNAL_HEADER, internalSecret)
                .body(new UpdateBalanceRequest(amount))
                .retrieve()
                .toBodilessEntity();
    }
}
