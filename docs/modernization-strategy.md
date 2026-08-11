# Incremental modernization strategy

## What is legacy here

`LegacyPremiumCalculator` uses hard-coded products, age bands, and imperative branching in one class. That shape is intentionally old-fashioned but neither insecure nor artificially broken. Its risk comes from concentrated, weakly explained business behavior—not from spectacle.

Before exposing it through a new boundary, characterization tests record exact outputs at age-band edges, coverage limits, product variants, rounding behavior, and invalid inputs. These tests describe observed compatibility; they do not claim the rules are ideal.

## Why not rewrite everything

A big-bang rewrite combines three risks: rediscovering undocumented rules, changing consumer contracts, and replacing deployment infrastructure at the same time. A passing new unit test cannot prove parity with behavior nobody captured. Incremental replacement keeps rollback possible while learning continues.

## Strangler Fig sequence

1. Characterize premium behavior without restructuring it.
2. Introduce a versioned HTTP contract and an application-owned `PremiumCalculator` port.
3. Place `LegacyPremiumCalculatorAdapter` behind that port; controllers and persistence never import legacy types.
4. Move low-risk capabilities first: product discovery, request validation, error contracts, and quote persistence.
5. Implement a modern calculator behind the same port only when rules and comparison data exist.
6. Shadow or compare calculations without changing customer-visible results.
7. Switch traffic with a reviewed configuration/release change; retire legacy code only after the rollback window closes.

```mermaid
stateDiagram-v2
  [*] --> CharacterizedLegacy
  CharacterizedLegacy --> ModernBoundary
  ModernBoundary --> DualEvaluation
  DualEvaluation --> ModernPrimary: reviewed parity evidence
  ModernPrimary --> ModernBoundary: rollback
  ModernPrimary --> LegacyRetired: rollback window closed
```

## Compatibility and rollback

- `/api/v1` DTOs are independent of legacy classes and JPA entities.
- Database changes are additive before code depends on them. Existing fields are not reinterpreted in place.
- One policy per quote is enforced both in the service and at the database boundary.
- A deployment rollback uses the previous immutable image and compatible schema. No rollback depends on rebuilding source.
- A calculator rollback restores the prior adapter binding/image while keeping the REST contract stable.
- Correlation IDs connect API responses with structured request logs to support incident investigation.

The executable recovery sequence and schema caveats are in the [deployment rollback runbook](rollback.md).

## Migration order

Product reads and quote creation move first because they expose a narrow, testable slice. Policy issuance follows once quote identity and persistence are stable. Complex underwriting, customer lifecycle, billing, and claims remain out of scope until their behaviors and ownership boundaries are understood.

## Exit criteria for the legacy calculator

Removal requires approved rule ownership, production-representative comparison results, no unexplained result drift, observable rollback signals, a tested prior-image rollback, and an elapsed compatibility window. Code cleanliness alone is not an exit criterion.
