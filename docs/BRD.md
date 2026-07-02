# Business Requirements: Location Reference Read Tier

## Objective
Provide a **low-latency, high-availability read API** for retail location reference data while keeping
the MDM system of record as the single source of truth for writes.

## In scope (v1)
- Lookup by **location number** (1–9999)
- Market listing by base division / region / market
- Org path resolution (`03:R2:M4`)
- Cache invalidation on lifecycle changes (open, remodel, close)
- Rate limiting per API client

## Out of scope (v1)
- GraphQL or BFF aggregation layers
- Real-time geo routing / drive-time
- Store hierarchy beyond four org levels
- Cross-banner shared location numbers

## Stakeholders
| Role | Need |
|---|---|
| Store operations apps | Fast site attributes by location number |
| Supply chain | DC and club lookups |
| Pricing / promo | Market membership lists |
| Platform SRE | Predictable Redis footprint, clear invalidation |

## Success metrics
| Metric | Target |
|---|---|
| p99 read latency (cache hit) | < 15 ms |
| Cache hit ratio (steady state) | > 95% |
| Stale read window after MDM change | < 5 s (event path) |
| MDM read QPS reduction | > 90% vs direct |
