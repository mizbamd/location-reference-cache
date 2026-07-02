package io.reference.location.messaging;

import io.reference.location.cache.LocationReadThroughCache;
import io.reference.location.domain.InvalidationScope;
import io.reference.location.domain.LocationChangedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class LocationInvalidationListener {

    private static final Logger log = LoggerFactory.getLogger(LocationInvalidationListener.class);

    private final LocationReadThroughCache cache;

    public LocationInvalidationListener(LocationReadThroughCache cache) {
        this.cache = cache;
    }

    @RabbitListener(queues = "${location.messaging.invalidation-queue:location.cache.invalidation}")
    public void onLocationChanged(LocationChangedEvent event) {
        log.info("invalidating scope={} locationNbr={}", event.scope(), event.locationNbr());
        switch (event.scope()) {
            case SITE -> {
                if (event.locationNbr() != null) {
                    cache.invalidateSite(event.locationNbr());
                }
            }
            case MARKET -> cache.invalidateMarket(
                    event.baseDivisionCode(), event.regionCode(), event.marketCode());
            case REGION -> cache.invalidateRegion(event.baseDivisionCode(), event.regionCode());
            case BASE_DIVISION -> cache.invalidateBaseDivision(event.baseDivisionCode());
        }
    }
}
