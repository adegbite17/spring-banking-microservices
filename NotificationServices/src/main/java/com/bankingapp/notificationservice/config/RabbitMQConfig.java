package com.bankingapp.notificationservice.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String USER_EXCHANGE       = "user.events";
    public static final String ACCOUNT_EXCHANGE    = "account.events";
    public static final String TRANSACTION_EXCHANGE = "transaction.events";

    public static final String USER_QUEUE        = "notification.user.queue";
    public static final String ACCOUNT_QUEUE     = "notification.account.queue";
    public static final String TRANSACTION_QUEUE = "notification.transaction.queue";

    @Bean TopicExchange userExchange()        { return new TopicExchange(USER_EXCHANGE); }
    @Bean TopicExchange accountExchange()     { return new TopicExchange(ACCOUNT_EXCHANGE); }
    @Bean TopicExchange transactionExchange() { return new TopicExchange(TRANSACTION_EXCHANGE); }

    @Bean Queue userQueue()        { return QueueBuilder.durable(USER_QUEUE).build(); }
    @Bean Queue accountQueue()     { return QueueBuilder.durable(ACCOUNT_QUEUE).build(); }
    @Bean Queue transactionQueue() { return QueueBuilder.durable(TRANSACTION_QUEUE).build(); }

    @Bean Binding userBinding()        { return BindingBuilder.bind(userQueue()).to(userExchange()).with("#"); }
    @Bean Binding accountBinding()     { return BindingBuilder.bind(accountQueue()).to(accountExchange()).with("#"); }
    @Bean Binding transactionBinding() { return BindingBuilder.bind(transactionQueue()).to(transactionExchange()).with("#"); }

    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());
        return template;
    }
}
