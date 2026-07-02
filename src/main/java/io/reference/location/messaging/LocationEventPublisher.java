package io.reference.location.messaging;

import io.reference.location.domain.InvalidationScope;
import io.reference.location.domain.LocationChangedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class LocationEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(LocationEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String routingKeyPrefix;
    private final boolean enabled;

    public LocationEventPublisher(
            RabbitTemplate rabbitTemplate,
            @Value("${location.messaging.exchange:location.events}") String exchange,
            @Value("${location.messaging.routing-key-prefix:location.changed}") String routingKeyPrefix,
            @Value("${location.messaging.enabled:true}") boolean enabled) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.routingKeyPrefix = routingKeyPrefix;
        this.enabled = enabled;
    }

    public void publish(LocationChangedEvent event) {
        if (!enabled) {
            log.info("messaging disabled; would publish {}", event);
            return;
        }
        String routingKey = buildRoutingKey(event);
        rabbitTemplate.convertAndSend(exchange, routingKey, event);
        log.info("published {} for location number {}", routingKey, event.locationNbr());
    }

    private String buildRoutingKey(LocationChangedEvent event) {
        return switch (event.scope()) {
            case SITE -> routingKeyPrefix + ".site." + event.locationNbr();
            case MARKET -> routingKeyPrefix + ".market." + event.baseDivisionCode() + "."
                    + event.regionCode() + "." + event.marketCode();
            case REGION -> routingKeyPrefix + ".region." + event.baseDivisionCode() + "." + event.regionCode();
            case BASE_DIVISION -> routingKeyPrefix + ".basedivision." + event.baseDivisionCode();
        };
    }
}
