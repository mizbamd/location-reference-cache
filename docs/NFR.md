# Non-Functional Requirements

## Performance
| Requirement | Value |
|---|---|
| p99 latency (L1 hit) | < 2 ms |
| p99 latency (Redis hit) | < 15 ms |
| p99 latency (MDM miss) | < 100 ms |
| Sustained read RPS per instance | 2,000+ |

## Availability
- Stateless API tier — scale horizontally behind load balancer.
- Redis cluster with replica for read failover (production).
- RabbitMQ quorum queue for invalidation (production).

## Security
- Rate limit by `X-Client-Id` header.
- Admin endpoints restricted to internal network / mTLS in production.
- No PII beyond public store addresses in cache payload.

## Observability
- Actuator: health, prometheus metrics.
- Log correlation: location number, client id, cache outcome (hit/miss/lock).

## Data retention
- Redis TTL default 15 minutes with jitter.
- MDM retention per enterprise records policy (authoritative).
