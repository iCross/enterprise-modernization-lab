# Enterprise Application Modernization Reference Architecture

[![PR Validation](https://github.com/iCross/enterprise-modernization-lab/actions/workflows/pr-validation.yml/badge.svg)](https://github.com/iCross/enterprise-modernization-lab/actions)
![Java 25](https://img.shields.io/badge/Java-25-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot 4.1](https://img.shields.io/badge/Spring_Boot-4.1-6DB33F?logo=springboot&logoColor=white)
![Podman Rootless](https://img.shields.io/badge/Podman-Rootless-892CA0?logo=podman&logoColor=white)
![Kubernetes](https://img.shields.io/badge/Kubernetes-Kustomize-326CE5?logo=kubernetes&logoColor=white)
![GHCR Container](https://img.shields.io/badge/Package-GHCR_Container-blue?logo=github&logoColor=white)

A hands-on reference implementation demonstrating a pragmatic approach to modernizing a fictional legacy policy application using Spring Boot, REST APIs, Podman, Kubernetes, Jenkins, Ansible, and a governed AI-assisted SDLC.


```mermaid
flowchart LR
    Client[API client] --> API[Spring Boot policy-api]
    API --> Shared[common-utils<br/>correlation + error contract]
    API --> ACL[Premium calculation port<br/>anti-corruption layer]
    ACL --> Legacy[Characterized legacy<br/>premium rules]
    API --> DB[(H2 local / PostgreSQL)]
    Source[Reviewed source] --> GitHub[GitHub PR checks]
    Source --> Jenkins[Jenkins full CI/CD]
    Jenkins --> OCI[Non-root OCI image<br/>rootless Podman runtime]
    OCI --> K8s[Kubernetes via Kustomize]
    Ansible[Ansible host preparation] --> OCI
```

### Demonstrated capabilities

- [Legacy modernization](docs/modernization-strategy.md) with characterization tests and a Strangler Fig seam
- Java 25 LTS, Spring Boot 4.1, versioned REST APIs, validation, Flyway, H2, and PostgreSQL
- [Small shared components](shared/common-utils) for safe correlation IDs and standard API errors
- Rootless-compatible [Podman / OCI image](Containerfile) and PostgreSQL [Compose workflow](containers/compose.yml)
- Security-hardened [Kubernetes / Kustomize](kubernetes) deployment with local and production-like overlays
- Full-lifecycle [Jenkins pipeline definition](Jenkinsfile) and focused [GitHub pull-request checks](.github/workflows/pr-validation.yml)
- Idempotent [Ansible host preparation](ansible/roles/podman_host)
- [AI-assisted SDLC](docs/ai-assisted-sdlc.md) with explicit human authority and traceability gates

## Modernization approach

This is intentionally one deployable application, not a collection of artificial microservices. The old-fashioned premium calculator remains a plain Java module whose behavior is frozen by characterization tests. The modern service calls it only through `PremiumCalculator`, an anti-corruption boundary that can later be switched to a new implementation without changing the HTTP contract.

| Boundary | Evidence | Why it exists |
| --- | --- | --- |
| Legacy behavior | [`legacy/policy-service`](legacy/policy-service) | Preserve known business behavior before changing it |
| Shared HTTP concerns | [`shared/common-utils`](shared/common-utils) | Reuse a small, stable error/correlation contract |
| Modern API | [`services/policy-api`](services/policy-api) | Own orchestration, DTOs, persistence, and compatibility |
| Delivery platform | [`Containerfile`](Containerfile), [`kubernetes`](kubernetes), [`Jenkinsfile`](Jenkinsfile) | Make build, security, and approval controls executable; document the manual rollback procedure |

See [architecture](docs/architecture.md) and [modernization strategy](docs/modernization-strategy.md) for trade-offs and rollback mechanics.

## Quick start

### Option A: Run directly from published GHCR Package (Zero-build)

If you want to run the pre-built non-root container directly from GitHub Container Registry without local build tools:

```bash
podman run -d -p 8080:8080 --name policy-api ghcr.io/icross/enterprise-modernization-lab/policy-api:latest
```

### Option B: Build and run from source

The shortest local build path uses a running Podman machine as its primary platform prerequisite; it also needs `make`, `curl`, and network access to pull builder images. Java and Maven run in the OCI builder image:

```bash
make container-smoke
```


For source-level development, install Java 25 and use the committed Maven Wrapper:

```bash
./mvnw verify
java -jar services/policy-api/target/policy-api-1.0.0-SNAPSHOT.jar
```

Try the API:

```bash
curl http://localhost:8080/api/v1/products

curl -i -X POST http://localhost:8080/api/v1/quotes \
  -H 'Content-Type: application/json' \
  -H 'X-Correlation-ID: portfolio-demo-1' \
  -d '{"productCode":"TERM_LIFE","applicantAge":35,"coverageAmount":100000}'

curl http://localhost:8080/actuator/health
```

The default profile uses an in-memory H2 database for a zero-dependency demo. To exercise the same Flyway migrations and API tests against PostgreSQL:

```bash
./scripts/postgres-integration-test.sh podman
```

To run the Compose developer environment, provide a disposable password through the environment; no credential is stored in the repository:

```bash
POSTGRES_PASSWORD="$(openssl rand -hex 16)" podman compose -f containers/compose.yml up --build
```

## Kubernetes locally

`kind` and `kubectl` are required. This creates a disposable cluster, loads the local image, waits for rollout, and checks health:

```bash
make k8s-up
make k8s-down
```

The base and local overlay use H2 for reproducibility. The production-like overlay requires a separately managed `policy-api-database` Secret; [`kubernetes/secret.example.yaml`](kubernetes/secret.example.yaml) documents keys but is never included in a Kustomization.

## API

| Method | Endpoint | Outcome |
| --- | --- | --- |
| `GET` | `/api/v1/products` | Lists active fictional products |
| `POST` | `/api/v1/quotes` | Persists a quote using the characterized premium boundary |
| `POST` | `/api/v1/policies` | Issues one policy per quote; duplicates return `409` |
| `GET` | `/api/v1/policies/{id}` | Returns a policy or a standard `404` error |
| `GET` | `/actuator/health` | Operational health; liveness/readiness groups are also enabled |

All responses include `X-Correlation-ID`. Unsafe caller values are replaced to prevent log injection. Validation and business errors share an `ApiError` contract without stack traces or internal class names.

## Delivery model

GitHub Actions intentionally defines fast PR feedback: build/tests, shell validation, and Kustomize rendering. Jenkins defines the full delivery lifecycle: PostgreSQL integration, filesystem/image scanning, packaging, Podman build, deployment validation, disposable development deployment, and a branch-restricted human approval before production-like deployment. The checked-in pipeline was syntax-validated; real registry and shared-cluster stages remain external integration points.

Common commands:

```bash
make test              # source tests
make verify            # build plus static infrastructure checks
make container-smoke   # Podman image build/run/health/non-root check
make security-scan     # Trivy filesystem and image gates
make k8s-up            # kind rollout and API smoke
```

See the [developer guide](docs/developer-guide.md), [security model](docs/security.md), [rollback runbook](docs/rollback.md), and [ADRs](docs/decisions) for operational details. The repository is fictional and contains no customer data, production credentials, or references to real engagements.

## Verification status

The source, PostgreSQL, rootless Podman, image, security, Ansible, Jenkins syntax, and disposable kind paths were exercised locally on 2026-08-11. GitHub-hosted execution, a real registry, shared clusters, external credentials, and production deployment remain environment-owned integration points and are not claimed as locally proven. See the exact [verification matrix](docs/verification.md).
