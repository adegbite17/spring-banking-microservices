package com.bankingapp.auditservice.messaging;

import com.bankingapp.auditservice.messaging.event.AccountEvent;
import com.bankingapp.auditservice.messaging.event.TransactionEvent;
import com.bankingapp.auditservice.messaging.event.UserEvent;
import com.bankingapp.auditservice.service.AuditService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import static com.bankingapp.auditservice.config.RabbitMQConfig.*;

@Component
public class AuditConsumer {

    private final AuditService auditService;

    public AuditConsumer(AuditService auditService) {
        this.auditService = auditService;
    }

    @RabbitListener(queues = USER_QUEUE)
    public void onUserEvent(UserEvent event) {
        auditService.record(event.eventType(), "user-service", event.userId(), event);
    }

    @RabbitListener(queues = ACCOUNT_QUEUE)
    public void onAccountEvent(AccountEvent event) {
        auditService.record(event.eventType(), "account-service", event.userId(), event);
    }

    @RabbitListener(queues = TRANSACTION_QUEUE)
    public void onTransactionEvent(TransactionEvent event) {
        auditService.record(event.eventType(), "transaction-service", event.userId(), event);
    }
}
