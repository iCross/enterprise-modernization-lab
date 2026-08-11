# ADR 0005: AI assistance remains under human engineering authority

Status: Accepted

## Decision

Allow coding agents to analyze and implement scoped work, but require human scope review, code review, and production approval. Automated quality and security gates cannot be bypassed by agent instructions.

## Rationale and consequences

Agents accelerate repository understanding and feedback but can generate plausible, unverified claims. Normal engineering evidence—diffs, tests, scans, approvals, immutable artifacts, and rollout results—remains authoritative. Teams must keep sensitive data out of prompts and record material assisted decisions.
