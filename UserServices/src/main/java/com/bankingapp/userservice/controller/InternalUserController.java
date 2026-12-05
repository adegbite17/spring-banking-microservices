package com.bankingapp.userservice.controller;

import com.bankingapp.userservice.dto.UserProfileResponse;
import com.bankingapp.userservice.entity.User;
import com.bankingapp.userservice.exception.ResourceNotFoundException;
import com.bankingapp.userservice.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/internal/users")
public class InternalUserController {

    private final UserRepository userRepository;
    private final String internalSecret;

    public InternalUserController(UserRepository userRepository,
                                  @Value("${internal.secret}") String internalSecret) {
        this.userRepository = userRepository;
        this.internalSecret = internalSecret;
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserProfileResponse> getById(@PathVariable UUID id,
                                                       @RequestHeader("X-Internal-Secret") String secret) {
        if (!internalSecret.equals(secret)) throw new AccessDeniedException("invalid internal secret");
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("user not found"));
        return ResponseEntity.ok(UserProfileResponse.from(user));
    }
}
