package com.bankingapp.notificationservice.messaging;

import com.bankingapp.notificationservice.config.RabbitMQConfig;
import com.bankingapp.notificationservice.messaging.event.AccountEvent;
import com.bankingapp.notificationservice.messaging.event.TransactionEvent;
import com.bankingapp.notificationservice.messaging.event.UserEvent;
import com.bankingapp.notificationservice.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class NotificationConsumer {

    private static final Logger log = LoggerFactory.getLogger(NotificationConsumer.class);

    private final NotificationService notificationService;

    public NotificationConsumer(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @RabbitListener(queues = RabbitMQConfig.USER_QUEUE)
    public void handleUserEvent(UserEvent event) {
        log.info("received user event, type={}, userId={}", event.eventType(), event.userId());
        String subject, body;
        switch (event.eventType()) {
            case "USER_REGISTERED" -> {
                subject = "Welcome to BankingApp";
                body = "Hi " + event.fullName() + ", your account has been created successfully.";
            }
            case "USER_LOGIN" -> {
                subject = "New login detected";
                body = "Hi " + event.fullName() + ", a new login was detected on your account.";
            }
            default -> { log.warn("unknown user event type={}", event.eventType()); return; }
        }
        notificationService.dispatch(event.userId(), event.eventType(),
                event.email(), event.phoneNumber(), subject, body);
    }

    @RabbitListener(queues = RabbitMQConfig.ACCOUNT_QUEUE)
    public void handleAccountEvent(AccountEvent event) {
        log.info("received account event, type={}, userId={}", event.eventType(), event.userId());
        String subject, body;
        switch (event.eventType()) {
            case "ACCOUNT_OPENED" -> {
                subject = "Account opened";
                body = "Your " + event.accountType() + " account " + event.accountNumber() + " has been opened.";
            }
            case "ACCOUNT_STATUS_CHANGED" -> {
                subject = "Account status updated";
                body = "Your account " + event.accountNumber() + " status has changed to " + event.status() + ".";
            }
            default -> { log.warn("unknown account event type={}", event.eventType()); return; }
        }
        notificationService.dispatch(event.userId(), event.eventType(),
                event.email(), event.phoneNumber(), subject, body);
    }

    @RabbitListener(queues = RabbitMQConfig.TRANSACTION_QUEUE)
    public void handleTransactionEvent(TransactionEvent event) {
        log.info("received transaction event, type={}, userId={}", event.eventType(), event.userId());
        String subject = switch (event.eventType()) {
            case "DEPOSIT"    -> "Deposit received";
            case "WITHDRAWAL" -> "Withdrawal processed";
            case "TRANSFER"   -> "Transfer processed";
            default -> { log.warn("unknown transaction event type={}", event.eventType()); yield null; }
        };
        if (subject == null) return;
        String body = event.amount() + " " + event.currency() + " — " + event.description()
                + " on account " + event.accountNumber() + ".";
        notificationService.dispatch(event.userId(), event.eventType(),
                event.email(), event.phoneNumber(), subject, body);
    }
}
