package io.reference.location.domain;

import java.time.Instant;

public record LocationChangedEvent(
        InvalidationScope scope,
        Integer locationNbr,
        String baseDivisionCode,
        String regionCode,
        String marketCode,
        String orgPath,
        long version,
        Instant occurredAt) {}
