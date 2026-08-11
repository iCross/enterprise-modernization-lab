# Developer guide

## Prerequisites

- Source workflow: Java 25; Maven is supplied by `./mvnw`.
- Container workflow: Podman 6 or another OCI-compatible runtime.
- Kubernetes workflow: kind and kubectl with built-in Kustomize.
- Automation validation: Ansible Core, ansible-lint, ShellCheck, and Trivy.

Prefer repository-owned commands. Do not add a second build script that duplicates Maven, Make, or the smoke scripts.

## Development loop

The examples use GNU `timeout` to bound unattended CI/agent runs. Stock macOS does not include it; run the command after `timeout -- <seconds>` directly when working interactively rather than installing another global package solely for this guide.

```bash
time timeout -- 300 ./mvnw -B -ntp verify
time timeout -- 900 make container-smoke
time timeout -- 300 ./scripts/postgres-integration-test.sh podman
time timeout -- 600 make k8s-up
make k8s-down
```

Use focused module tests during implementation, then run the complete relevant gate before committing. Preserve characterization tests unless an approved business-rule change explicitly changes their expected output.

## Branch and review workflow

Use a short-lived branch, Conventional Commits, and a pull request. The PR must state compatibility impact, rollback path, AI assistance, and evidence. GitHub Actions gives fast feedback; Jenkins is authoritative for the full PostgreSQL/container/security/deployment lifecycle. A green agent review cannot substitute for a human reviewer.

Suggested commit boundaries follow system behavior: characterize legacy rules, expose an API seam, extract a stable shared concern, add an OCI image, add deployment automation, and document decisions. Avoid a single generated commit when normal history is available.

## Configuration

| Variable | Purpose | Default |
| --- | --- | --- |
| `SERVER_PORT` | HTTP listener | `8080` |
| `SPRING_PROFILES_ACTIVE` | Select `postgres` for external DB | default/H2 |
| `DB_URL` | JDBC connection URL | in-memory H2 |
| `DB_USERNAME` | Database user | `sa` locally |
| `DB_PASSWORD` | Database secret | empty only for local H2 |

Never add real values to example files. Use disposable secrets locally and the approved credential/secret manager in shared environments.

## Troubleshooting

Start with the failing gate, preserve its exact output, and use the response `X-Correlation-ID` to find structured logs. For Kubernetes, check `kubectl describe`, pod logs, readiness, and rendered overlay before changing probes. For database failures, run Flyway from an empty PostgreSQL instance; do not “fix” compatibility by allowing Hibernate to mutate the schema.
