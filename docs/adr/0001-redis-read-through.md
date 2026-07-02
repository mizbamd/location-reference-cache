# ADR 0001: Redis as read-through cache

## Status
Accepted

## Context
Location lookups are read-heavy and tolerate minute-level staleness with event-driven invalidation.
We need sub-15ms p99 and org-scoped purge without scanning all keys.

## Decision
Use **Redis read-through** with JSON values, SETNX stampede locks, TTL jitter, and org membership SETs.

## Consequences
- Positive: Predictable key schema; horizontal API scaling; market-level invalidation without KEYS scan.
- Negative: Operational dependency on Redis; must handle cold start and Redis outages explicitly.
