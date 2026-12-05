package com.bankingapp.accountservice.repository;

import com.bankingapp.accountservice.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AccountRepository extends JpaRepository<Account, UUID> {
    List<Account> findAllByUserId(UUID userId);
    boolean existsByAccountNumber(String accountNumber);
    Optional<Account> findByIdAndUserId(UUID id, UUID userId);
    Optional<Account> findByAccountNumber(String accountNumber);
}
