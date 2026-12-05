package com.bankingapp.userservice.repository;

import com.bankingapp.userservice.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

// Every method below is a derived query or a bound JPQL query, Spring Data
// generates a prepared statement with placeholders for these at startup.
// This is what protects the app from SQL injection, do not add a native
// query anywhere in this project that concatenates user supplied strings.
public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    boolean existsByUsername(String username);
}
