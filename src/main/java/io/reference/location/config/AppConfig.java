package io.reference.location.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    @Bean
    ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        return mapper;
    }

    @Bean
    Jackson2JsonMessageConverter jackson2JsonMessageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }

    @Bean
    TopicExchange locationEventsExchange(@Value("${location.messaging.exchange:location.events}") String exchange) {
        return new TopicExchange(exchange);
    }

    @Bean
    Queue locationInvalidationQueue(
            @Value("${location.messaging.invalidation-queue:location.cache.invalidation}") String queueName) {
        return QueueBuilder.durable(queueName)
                .deadLetterExchange("location.events.dlx")
                .deadLetterRoutingKey("location.invalid.dlq")
                .build();
    }

    @Bean
    Queue locationInvalidationDlq() {
        return QueueBuilder.durable("location.cache.invalidation.dlq").build();
    }

    @Bean
    TopicExchange locationDeadLetterExchange() {
        return new TopicExchange("location.events.dlx");
    }

    @Bean
    Binding invalidationBinding(
            Queue locationInvalidationQueue,
            TopicExchange locationEventsExchange,
            @Value("${location.messaging.routing-key-prefix:location.changed}") String prefix) {
        return BindingBuilder.bind(locationInvalidationQueue)
                .to(locationEventsExchange)
                .with(prefix + ".#");
    }

    @Bean
    Binding dlqBinding(Queue locationInvalidationDlq, TopicExchange locationDeadLetterExchange) {
        return BindingBuilder.bind(locationInvalidationDlq)
                .to(locationDeadLetterExchange)
                .with("location.invalid.dlq");
    }
}
