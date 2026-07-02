# Cost Savings Analysis

## Baseline: direct MDM reads
Assume 400 consuming services × 50 QPS average location lookups = **20,000 QPS** to MDM Postgres.

| Cost driver | Monthly estimate |
|---|---|
| MDM DB scale-up (IOPS, replicas) | $18,000 |
| Connection pool pressure / incident toil | $4,000 (eng hours) |

## With read tier
| Layer | QPS absorbed | Infra |
|---|---|---|
| Caffeine L1 (2 hot keys @ 30% traffic) | ~6,000 | In-process |
| Redis (95% hit of remainder) | ~13,300 | ~$800/mo cluster |
| MDM (5% miss) | ~1,000 | Existing tier sufficient |

**Estimated monthly savings: ~$20,000** (DB scale avoidance + reduced incident load).

## Break-even
Redis + RabbitMQ footprint pays back when MDM would otherwise require a second read replica
or p99 latency SLO breaches drive cache-as-afterthought sprawl in every team.
