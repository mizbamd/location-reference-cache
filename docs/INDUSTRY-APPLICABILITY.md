# Industry Applicability

## Retail & grocery
- Store/club/DC lookup by site number
- Market and region roll-ups for pricing zones
- Remodel / closure lifecycle driving cache invalidation

## Hospitality & QSR
- Property number → brand, timezone, trade area
- Franchise vs corporate site types map to `SiteType`

## Healthcare provider networks
- Facility ID → address, campus org path
- Lower cardinality than retail but same read amplification pattern

## Logistics & 3PL
- Warehouse number → node attributes for routing systems
- DC-heavy workloads benefit from org SET invalidation

## Pattern portability
The implementation is **not retail-specific** in code — only sample data and hierarchy labels.
Any domain with a stable numeric site ID, hierarchical roll-ups, and read-heavy consumers
fits the same Redis + event invalidation shape.
