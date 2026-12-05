package com.bankingapp.userservice.messaging;

import com.bankingapp.userservice.config.RabbitMQConfig;
import com.bankingapp.userservice.messaging.event.UserEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class UserEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(UserEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    public UserEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publish(UserEvent event) {
        try {
            rabbitTemplate.convertAndSend(RabbitMQConfig.USER_EXCHANGE, event.eventType(), event);
            log.info("published user event, type={}, userId={}", event.eventType(), event.userId());
        } catch (Exception e) {
            log.error("failed to publish user event, type={}, reason={}", event.eventType(), e.getMessage());
        }
    }
}
