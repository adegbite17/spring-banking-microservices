package com.bankingapp.transactionservice.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Component
public class UserServiceClient {

    private static final String INTERNAL_HEADER = "X-Internal-Secret";

    private final RestClient restClient;
    private final String internalSecret;

    public UserServiceClient(
            @Value("${user-service.url}") String userServiceUrl,
            @Value("${internal.secret}") String internalSecret) {
        this.restClient = RestClient.builder().baseUrl(userServiceUrl).build();
        this.internalSecret = internalSecret;
    }

    public UserDto getUserById(UUID userId) {
        return restClient.get()
                .uri("/internal/users/{id}", userId)
                .header(INTERNAL_HEADER, internalSecret)
                .retrieve()
                .body(UserDto.class);
    }
}
