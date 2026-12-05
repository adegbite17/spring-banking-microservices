package com.bankingapp.userservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

// Bound from the jwt.* keys in application.yml. The secret itself always
// comes from an environment variable in every environment beyond local dev,
// it must never be a literal string committed to source control.
@ConfigurationProperties(prefix = "jwt")
public record JwtProperties(
        String secret,
        long expirationSeconds
) {
}
