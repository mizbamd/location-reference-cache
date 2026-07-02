# System Design: location-reference-cache

## 1. Problem
Hundreds of microservices need **location number → site attributes** and **market roll-ups** at sub-10ms p99.
The MDM system of record cannot absorb that read volume. A dedicated **read tier** with cache discipline
is the product — not an afterthought in front of Postgres.

## 2. Hierarchy (exclusive ownership)
```
Base Division (01–04)
  └── Region (R1–R3)
        └── Market (M1–M6)
              └── Site (location number 1–9999)
```

| Level | Key example | Leaf types |
|---|---|---|
| Base division | `01` | — |
| Region | `R2` | — |
| Market | `M4` | — |
| Site | `4821` | STORE, CLUB, DC |

`orgPath` example: `03:R2:M4`. Location numbers are **globally unique** (not reused across markets).

## 3. Read path
```mermaid
flowchart LR
  client[Consumer] --> api[REST API]
  api --> rl[Rate limiter Redis]
  rl --> l1[Caffeine L1 hot keys]
  l1 --> redis[Redis read-through]
  redis --> mdm[(Location MDM)]
```

1. **L1** — Caffeine for configured hot location numbers (`1234`, `8888`).
2. **Redis** — JSON blob per site; org SET indexes for scoped invalidation.
3. **MDM** — H2 (local) or PostgreSQL (Docker); authoritative on miss.

## 4. Cache entry lifecycle
See [cache-entry-state diagram](cache-entry-state.mmd).

States: **MISS → LOCKED_LOAD → CACHED → INVALIDATED → (re)LOAD**.

## 5. Invalidation path
```mermaid
sequenceDiagram
  participant Admin
  participant MDM
  participant Rabbit as RabbitMQ
  participant Listener
  participant Redis
  Admin->>MDM: lifecycle change
  MDM->>Rabbit: location.changed.site.{nbr}
  Rabbit->>Listener: LocationChangedEvent
  Listener->>Redis: DEL loc key + org fan-out
```

Routing keys: `location.changed.site.{nbr}`, `.market.{bd}.{region}.{market}`, etc.

## 6. Redis key schema
| Key | Purpose |
|---|---|
| `loc:US:{locationNbr:04d}:v1` | Site JSON |
| `loc:US:{locationNbr:04d}:lock` | Stampede lock |
| `org:{bd}:{region}:{market}:stores` | Market membership SET |
| `org:{bd}:{region}:stores` | Region roll-up SET |
| `org:{bd}:stores` | Base division roll-up SET |
| `ratelimit:{clientId}:{minute}` | Per-client throttle |

## 7. Failure modes
| Failure | Mitigation |
|---|---|
| Redis down | Degrade to MDM direct (higher latency); alert |
| Stampede on hot key | SETNX lock + double-check; L1 for known hot keys |
| Stale cache after MDM fix | Rabbit invalidation + nightly warm job |
| Thundering herd on TTL expiry | TTL jitter ±10% |

## 8. ADRs
- [0001-redis-read-through.md](adr/0001-redis-read-through.md)
- [0002-rabbitmq-invalidation.md](adr/0002-rabbitmq-invalidation.md)
- [0003-hot-key-l1-caffeine.md](adr/0003-hot-key-l1-caffeine.md)
