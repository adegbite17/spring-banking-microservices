package com.bankingapp.notificationservice.service;

import com.bankingapp.notificationservice.dto.NotificationResponse;
import com.bankingapp.notificationservice.entity.Notification;
import com.bankingapp.notificationservice.entity.NotificationChannel;
import com.bankingapp.notificationservice.exception.ResourceNotFoundException;
import com.bankingapp.notificationservice.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final EmailDispatcher emailDispatcher;
    private final SmsDispatcher smsDispatcher;

    public NotificationService(NotificationRepository notificationRepository,
                               EmailDispatcher emailDispatcher,
                               SmsDispatcher smsDispatcher) {
        this.notificationRepository = notificationRepository;
        this.emailDispatcher = emailDispatcher;
        this.smsDispatcher = smsDispatcher;
    }

    @Transactional
    public void dispatch(UUID userId, String type, String email, String phone,
                         String subject, String body) {
        // Email
        emailDispatcher.send(email, subject, body);
        persist(userId, type, NotificationChannel.EMAIL, subject, body);

        // SMS
        if (phone != null) {
            smsDispatcher.send(phone, subject + ": " + body);
            persist(userId, type, NotificationChannel.SMS, subject, body);
        }

        // In-app
        persist(userId, type, NotificationChannel.IN_APP, subject, body);
    }

    public List<NotificationResponse> getMyNotifications(UUID userId) {
        return notificationRepository.findAllByUserIdOrderByCreatedAtDesc(userId)
                .stream().map(NotificationResponse::from).toList();
    }

    @Transactional
    public NotificationResponse markAsRead(UUID notificationId, UUID userId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("notification not found"));
        if (!notification.getUserId().equals(userId)) {
            throw new ResourceNotFoundException("notification not found");
        }
        notification.setRead(true);
        return NotificationResponse.from(notificationRepository.save(notification));
    }

    public List<NotificationResponse> getAllNotifications() {
        return notificationRepository.findAll().stream()
                .map(NotificationResponse::from).toList();
    }

    private void persist(UUID userId, String type, NotificationChannel channel,
                         String subject, String body) {
        notificationRepository.save(Notification.builder()
                .userId(userId).type(type).channel(channel)
                .subject(subject).body(body).build());
    }
}
