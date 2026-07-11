package com.ticket.service.demo.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {
    public static final String USER_EXCHANGE = "user.exchange";
    public static final String USER_QUEUE = "user.create.queue";
    public static final String USER_ROUTING_KEY = "user.created";

    public static final String INVOICE_EXCHANGE = "invoice.exchange";
    public static final String INVOICE_QUEUE = "invoice.create.queue";
    public static final String INVOICE_ROUTING_KEY = "invoice.created";

    public static final String TICKET_EXCHANGE = "ticket.exchange";
    public static final String TICKET_QUEUE = "ticket.create.queue";
    public static final String TICKET_ROUTING_KEY = "ticket.created";

    @Bean
    public Queue userQueue() {
        return new Queue(USER_QUEUE, true); // durable
    }

    @Bean
    public Queue invoiceQueue() {
        return new Queue(INVOICE_QUEUE, true);
    }

    @Bean
    public TopicExchange userExchange() {
        return new TopicExchange(USER_EXCHANGE);
    }

    @Bean
    public Binding userBinding(Queue userQueue, TopicExchange userExchange) {
        return BindingBuilder
                .bind(userQueue)
                .to(userExchange)
                .with(USER_ROUTING_KEY);
    }

    @Bean
    public TopicExchange invoiceExchange() {
        return new TopicExchange(INVOICE_EXCHANGE);
    }

    @Bean
    public Binding invoiceBinding(Queue invoiceQueue, TopicExchange invoiceExchange) {
        return BindingBuilder
                .bind(invoiceQueue)
                .to(invoiceExchange)
                .with(INVOICE_ROUTING_KEY);
    }

    @Bean
    public TopicExchange ticketExchange() {
        return new TopicExchange(TICKET_EXCHANGE);
    }

    @Bean
    public Binding ticketBinding(Queue ticketQueue, TopicExchange ticketExchange) {
        return BindingBuilder
                .bind(ticketQueue)
                .to(ticketExchange)
                .with(TICKET_ROUTING_KEY);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public Queue ticketQueue() {
        return new Queue(TICKET_QUEUE, true); // durable
    }
}