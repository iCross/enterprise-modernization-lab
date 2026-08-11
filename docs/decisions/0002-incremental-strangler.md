# ADR 0002: Incremental modernization with a Strangler Fig seam

Status: Accepted

## Decision

Characterize the legacy calculator and call it through an application-owned port/adapter. Replace that implementation incrementally without changing `/api/v1`.

## Rationale and consequences

This isolates undocumented behavior and makes rollback possible. It temporarily retains legacy and modern code in one build, but that cost is visible and bounded. Direct imports of legacy code outside the adapter are not allowed because they create new coupling instead of shrinking it.
