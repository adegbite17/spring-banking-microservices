package com.bankingapp.userservice;

import com.bankingapp.userservice.dto.AdminUserResponse;
import com.bankingapp.userservice.dto.ChangeRoleRequest;
import com.bankingapp.userservice.dto.MessageResponse;
import com.bankingapp.userservice.entity.User;
import com.bankingapp.userservice.entity.UserRole;
import com.bankingapp.userservice.exception.ResourceNotFoundException;
import com.bankingapp.userservice.repository.UserRepository;
import com.bankingapp.userservice.service.AdminService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    @Mock UserRepository userRepository;
    @InjectMocks AdminService adminService;

    private User user;
    private UUID userId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        user = User.builder()
                .email("admin@example.com")
                .passwordHash("hash")
                .fullName("Admin User")
                .phoneNumber("+1234567890")
                .username("adminuser")
                .role(UserRole.ROLE_CUSTOMER)
                .accountLocked(false)
                .failedLoginAttempts(0)
                .enabled(true)
                .emailVerified(true)
                .build();
    }

    @Test
    void getAllUsers_returnsMappedList() {
        when(userRepository.findAll()).thenReturn(List.of(user));
        List<AdminUserResponse> result = adminService.getAllUsers();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).email()).isEqualTo("admin@example.com");
    }

    @Test
    void getUserById_notFound_throwsResourceNotFoundException() {
        when(userRepository.findById(any(UUID.class))).thenReturn(Optional.empty());
        assertThatThrownBy(() -> adminService.getUserById(userId))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getUserById_found_returnsResponse() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        AdminUserResponse result = adminService.getUserById(userId);
        assertThat(result.email()).isEqualTo("admin@example.com");
    }

    @Test
    void setAccountLocked_true_locksAccount() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.save(any())).thenReturn(user);

        AdminUserResponse result = adminService.setAccountLocked(userId, true);

        assertThat(user.isAccountLocked()).isTrue();
        assertThat(result).isNotNull();
    }

    @Test
    void setAccountLocked_false_unlocksAndResetsAttempts() {
        user.setAccountLocked(true);
        user.setFailedLoginAttempts(5);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.save(any())).thenReturn(user);

        adminService.setAccountLocked(userId, false);

        assertThat(user.isAccountLocked()).isFalse();
        assertThat(user.getFailedLoginAttempts()).isEqualTo(0);
    }

    @Test
    void changeRole_updatesRole() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.save(any())).thenReturn(user);

        adminService.changeRole(userId, new ChangeRoleRequest(UserRole.ROLE_ADMIN));

        assertThat(user.getRole()).isEqualTo(UserRole.ROLE_ADMIN);
    }

    @Test
    void deleteUser_notFound_throwsResourceNotFoundException() {
        when(userRepository.findById(any(UUID.class))).thenReturn(Optional.empty());
        assertThatThrownBy(() -> adminService.deleteUser(userId))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deleteUser_success_callsDeleteById() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        MessageResponse result = adminService.deleteUser(userId);

        verify(userRepository).deleteById(userId);
        assertThat(result.message()).isEqualTo("user deleted");
    }
}
