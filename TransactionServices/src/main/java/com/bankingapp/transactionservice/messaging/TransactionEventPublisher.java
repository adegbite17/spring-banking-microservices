package com.bankingapp.transactionservice.messaging;

import com.bankingapp.transactionservice.config.RabbitMQConfig;
import com.bankingapp.transactionservice.messaging.event.TransactionEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class TransactionEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(TransactionEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    public TransactionEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publish(TransactionEvent event) {
        try {
            rabbitTemplate.convertAndSend(RabbitMQConfig.TRANSACTION_EXCHANGE, event.eventType(), event);
            log.info("published transaction event, type={}, userId={}", event.eventType(), event.userId());
        } catch (Exception e) {
            log.error("failed to publish transaction event, type={}, reason={}", event.eventType(), e.getMessage());
        }
    }
}
