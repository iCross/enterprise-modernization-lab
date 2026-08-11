# ADR 0004: Jenkins owns the full CI/CD lifecycle

Status: Accepted

## Decision

Use GitHub Actions for fast pull-request validation and Jenkins for PostgreSQL integration, image build/scan, deployment validation, environment credentials, rollout, and production-like approval.

## Rationale and consequences

This avoids maintaining two full pipelines and demonstrates enterprise pipeline-as-code. Jenkins agents require Podman, kubectl, Ansible, and Trivy. Deployment stages are opt-in, branch restricted, and credential scoped; production-like delivery additionally requires a named human approver.
