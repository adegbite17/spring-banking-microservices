package com.bankingapp.transactionservice.repository;

import com.bankingapp.transactionservice.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {

    @Query("SELECT t FROM Transaction t WHERE t.sourceAccountId IN :accountIds OR t.targetAccountId IN :accountIds ORDER BY t.createdAt DESC")
    List<Transaction> findAllByAccountIds(@Param("accountIds") List<UUID> accountIds);
}
