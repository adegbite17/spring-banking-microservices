package com.bankingapp.userservice.service;

import com.bankingapp.userservice.dto.AdminUserResponse;
import com.bankingapp.userservice.dto.ChangeRoleRequest;
import com.bankingapp.userservice.dto.MessageResponse;
import com.bankingapp.userservice.entity.User;
import com.bankingapp.userservice.exception.ResourceNotFoundException;
import com.bankingapp.userservice.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class AdminService {

    private static final Logger log = LoggerFactory.getLogger(AdminService.class);

    private final UserRepository userRepository;

    public AdminService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<AdminUserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(AdminUserResponse::from)
                .toList();
    }

    public AdminUserResponse getUserById(UUID id) {
        return AdminUserResponse.from(findOrThrow(id));
    }

    @Transactional
    public AdminUserResponse setAccountLocked(UUID id, boolean locked) {
        User user = findOrThrow(id);
        user.setAccountLocked(locked);
        if (!locked) user.setFailedLoginAttempts(0);
        log.info("account locked={} by admin, userId={}", locked, id);
        return AdminUserResponse.from(userRepository.save(user));
    }

    @Transactional
    public AdminUserResponse setAccountEnabled(UUID id, boolean enabled) {
        User user = findOrThrow(id);
        user.setEnabled(enabled);
        log.info("account enabled={} by admin, userId={}", enabled, id);
        return AdminUserResponse.from(userRepository.save(user));
    }

    @Transactional
    public AdminUserResponse changeRole(UUID id, ChangeRoleRequest request) {
        User user = findOrThrow(id);
        user.setRole(request.role());
        log.info("role changed to {} by admin, userId={}", request.role(), id);
        return AdminUserResponse.from(userRepository.save(user));
    }

    @Transactional
    public MessageResponse deleteUser(UUID id) {
        findOrThrow(id);
        userRepository.deleteById(id);
        log.info("user deleted by admin, userId={}", id);
        return new MessageResponse("user deleted");
    }

    // Support-accessible: read-only + unlock only
    public AdminUserResponse unlockAccount(UUID id) {
        return setAccountLocked(id, false);
    }

    private User findOrThrow(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("user not found"));
    }
}
