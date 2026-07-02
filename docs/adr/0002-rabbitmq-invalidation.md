# ADR 0002: RabbitMQ for cache invalidation

## Status
Accepted

## Context
MDM writes are infrequent but must propagate to all API instances within seconds.
Pub/sub without persistence risks dropped invalidations during deploys.

## Decision
Publish `LocationChangedEvent` to topic exchange `location.events` with routing `location.changed.#`.
Each API instance consumes via durable queue `location.cache.invalidation` with DLQ.

## Consequences
- Positive: At-least-once invalidation; scoped routing keys (site, market, region, base division).
- Negative: RabbitMQ ops overhead; listener disabled by default in local profile.
