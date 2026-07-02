# ADR 0003: Caffeine L1 for hot location numbers

## Status
Accepted

## Context
A small set of location numbers (e.g. default stores used in integration tests and HQ dashboards)
can absorb disproportionate traffic and cause Redis hot spots.

## Decision
Maintain an in-process **Caffeine cache** for configurable hot keys with short TTL (30s).
Invalidate L1 on RabbitMQ events alongside Redis DEL.

## Consequences
- Positive: Protects Redis and MDM from stampede on known hot keys; minimal config surface.
- Negative: Brief per-instance staleness (≤30s) if invalidation missed — acceptable for v1.
