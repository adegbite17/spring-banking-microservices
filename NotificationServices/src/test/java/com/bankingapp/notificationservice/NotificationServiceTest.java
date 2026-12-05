package com.bankingapp.notificationservice;

import com.bankingapp.notificationservice.dto.NotificationResponse;
import com.bankingapp.notificationservice.entity.Notification;
import com.bankingapp.notificationservice.entity.NotificationChannel;
import com.bankingapp.notificationservice.exception.ResourceNotFoundException;
import com.bankingapp.notificationservice.repository.NotificationRepository;
import com.bankingapp.notificationservice.service.EmailDispatcher;
import com.bankingapp.notificationservice.service.NotificationService;
import com.bankingapp.notificationservice.service.SmsDispatcher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock NotificationRepository notificationRepository;
    @Mock EmailDispatcher emailDispatcher;
    @Mock SmsDispatcher smsDispatcher;

    @InjectMocks NotificationService notificationService;

    private UUID userId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
    }

    private Notification buildNotification(UUID id, UUID owner, boolean read) {
        Notification n = Notification.builder()
                .userId(owner)
                .type("USER_REGISTERED")
                .channel(NotificationChannel.IN_APP)
                .subject("Welcome")
                .body("Hello")
                .build();
        n.setRead(read);
        return n;
    }

    // ── dispatch ──────────────────────────────────────────────────────────────

    @Test
    void dispatch_withPhone_sendsEmailSmsAndPersistsThreeRecords() {
        when(notificationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        notificationService.dispatch(userId, "USER_REGISTERED", "u@example.com",
                "+1234567890", "Welcome", "Hello");

        verify(emailDispatcher).send("u@example.com", "Welcome", "Hello");
        verify(smsDispatcher).send(anyString(), anyString());
        verify(notificationRepository, times(3)).save(any());
    }

    @Test
    void dispatch_withoutPhone_sendsEmailOnlyAndPersistsTwoRecords() {
        when(notificationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        notificationService.dispatch(userId, "USER_REGISTERED", "u@example.com",
                null, "Welcome", "Hello");

        verify(emailDispatcher).send("u@example.com", "Welcome", "Hello");
        verify(smsDispatcher, never()).send(anyString(), anyString());
        verify(notificationRepository, times(2)).save(any());
    }

    @Test
    void dispatch_persistsCorrectChannels() {
        when(notificationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        notificationService.dispatch(userId, "USER_LOGIN", "u@example.com",
                "+1", "Login", "New login");

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository, times(3)).save(captor.capture());
        List<String> channels = captor.getAllValues().stream()
                .map(n -> n.getChannel().name()).toList();
        assertThat(channels).containsExactlyInAnyOrder("EMAIL", "SMS", "IN_APP");
    }

    // ── getMyNotifications ────────────────────────────────────────────────────

    @Test
    void getMyNotifications_returnsMappedList() {
        Notification n = buildNotification(UUID.randomUUID(), userId, false);
        when(notificationRepository.findAllByUserIdOrderByCreatedAtDesc(userId))
                .thenReturn(List.of(n));

        List<NotificationResponse> result = notificationService.getMyNotifications(userId);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).userId()).isEqualTo(userId);
        assertThat(result.get(0).read()).isFalse();
    }

    @Test
    void getMyNotifications_empty_returnsEmptyList() {
        when(notificationRepository.findAllByUserIdOrderByCreatedAtDesc(userId))
                .thenReturn(List.of());

        assertThat(notificationService.getMyNotifications(userId)).isEmpty();
    }

    // ── markAsRead ────────────────────────────────────────────────────────────

    @Test
    void markAsRead_notFound_throwsResourceNotFoundException() {
        UUID notifId = UUID.randomUUID();
        when(notificationRepository.findById(notifId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> notificationService.markAsRead(notifId, userId))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void markAsRead_wrongUser_throwsResourceNotFoundException() {
        UUID notifId = UUID.randomUUID();
        Notification n = buildNotification(notifId, UUID.randomUUID(), false);
        when(notificationRepository.findById(notifId)).thenReturn(Optional.of(n));

        assertThatThrownBy(() -> notificationService.markAsRead(notifId, userId))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void markAsRead_success_setsReadTrue() {
        UUID notifId = UUID.randomUUID();
        Notification n = buildNotification(notifId, userId, false);
        when(notificationRepository.findById(notifId)).thenReturn(Optional.of(n));
        when(notificationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        NotificationResponse result = notificationService.markAsRead(notifId, userId);

        assertThat(n.isRead()).isTrue();
        assertThat(result.read()).isTrue();
    }

    // ── getAllNotifications ────────────────────────────────────────────────────

    @Test
    void getAllNotifications_returnsMappedList() {
        Notification n = buildNotification(UUID.randomUUID(), userId, false);
        when(notificationRepository.findAll()).thenReturn(List.of(n));

        List<NotificationResponse> result = notificationService.getAllNotifications();

        assertThat(result).hasSize(1);
    }
}