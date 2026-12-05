package com.bankingapp.accountservice.messaging;

import com.bankingapp.accountservice.config.RabbitMQConfig;
import com.bankingapp.accountservice.messaging.event.AccountEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class AccountEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(AccountEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    public AccountEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publish(AccountEvent event) {
        try {
            rabbitTemplate.convertAndSend(RabbitMQConfig.ACCOUNT_EXCHANGE, event.eventType(), event);
            log.info("published account event, type={}, userId={}", event.eventType(), event.userId());
        } catch (Exception e) {
            log.error("failed to publish account event, type={}, reason={}", event.eventType(), e.getMessage());
        }
    }
}
