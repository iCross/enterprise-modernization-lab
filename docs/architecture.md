# Architecture

## Context

The lab models an organization that must expose policy capabilities safely while a tightly coupled calculation component still carries trusted behavior. The design optimizes for a visible migration seam, reproducible delivery, and rollback—not domain breadth.

```mermaid
C4Context
  title Policy modernization context
  Person(user, "API consumer", "Creates quotes and policies")
  System(api, "Policy API", "Versioned Spring Boot boundary")
  System_Ext(legacy, "Legacy premium logic", "Characterized calculation behavior")
  SystemDb(db, "Policy database", "H2 locally; PostgreSQL for production-like use")
  Rel(user, api, "HTTPS/JSON")
  Rel(api, legacy, "In-process port/adapter")
  Rel(api, db, "JPA/Flyway")
```

## Runtime responsibilities

`policy-api` is the only executable. Controllers validate request shape and delegate to an application service. JPA entities and repositories stay local to the service; external DTOs do not leak persistence details. The database enforces the one-policy-per-quote invariant with a unique constraint, while the service converts the race-safe constraint failure to a `409` response.

`legacy-policy-service` is deliberately plain Java. It owns no Spring, HTTP, or persistence concerns. Exact characterization examples lock its age bands, product rates, bounds, and rounding behavior.

`common-utils` contains only cross-service HTTP semantics that are likely to remain stable: `ApiError`, `ApiViolation`, safe correlation-ID normalization, request context, and the servlet filter. Domain validation remains service-local because sharing volatile business rules would couple service release cycles.

## Request path

```mermaid
sequenceDiagram
  participant C as Client
  participant F as CorrelationIdFilter
  participant A as Policy API
  participant P as PremiumCalculator port
  participant L as Legacy adapter
  participant D as Database
  C->>F: POST /api/v1/quotes
  F->>F: validate or generate correlation ID
  F->>A: validated DTO
  A->>D: load active product
  A->>P: calculate product/age/coverage
  P->>L: invoke characterized implementation
  L-->>A: annual premium
  A->>D: persist quote
  A-->>C: 201 + Location + correlation ID
```

## Data and consistency

- Monetary values use `BigDecimal` and `NUMERIC(19,2)`, never binary floating point.
- Identifiers are UUID strings; readable policy numbers are separate immutable values.
- `Instant` represents audit timestamps and `LocalDate` represents policy effective dates.
- Flyway is the sole schema initialization mechanism. Hibernate validates rather than mutates the schema.
- H2 PostgreSQL mode keeps the first-run experience small, but `scripts/postgres-integration-test.sh` is the authoritative database compatibility check.

## Operations

The image runs as UID/GID 10001 with no privilege escalation. Kubernetes supplies `/tmp` as a bounded `emptyDir`, disables service-account token mounting, drops capabilities, uses `RuntimeDefault` seccomp, and defines startup/readiness/liveness probes. Structured JSON logs include correlation IDs through MDC. Actuator exposes only health, info, metrics, and Prometheus-compatible metrics endpoints.

## Deliberate exclusions

There is no customer CRUD, message broker, service mesh, cloud controller, rules platform, or observability stack. Adding those would hide the modernization and delivery decisions under generated infrastructure. A production program would introduce them only against a measured requirement.
