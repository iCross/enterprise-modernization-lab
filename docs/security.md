# Security model

## Threat boundaries

The public API accepts untrusted JSON and correlation headers. The build consumes third-party dependencies and base images. Jenkins holds environment-specific credentials. Kubernetes receives database connection secrets. Controls are placed at each boundary rather than concentrated in one scanner.

## Implemented controls

- Bean Validation bounds request fields; standard errors do not expose stack traces or class names.
- Correlation IDs allow only a 64-character safe alphabet, preventing newline-based log injection.
- Request bodies and applicant details are not logged.
- Flyway owns schema changes; Hibernate uses `validate`.
- The OCI runtime is non-root (UID 10001). Kubernetes adds read-only root filesystem, no privilege escalation, dropped capabilities, `RuntimeDefault` seccomp, and no mounted service-account token.
- Kubernetes workload resources and temporary storage are bounded; the raw container smoke path separately bounds its writable `/tmp` tmpfs.
- Trivy scans the repository/dependencies and built image for HIGH/CRITICAL vulnerabilities in Jenkins and `make security-scan`.
- GitHub Actions are pinned to commit SHAs and receive read-only contents permission.
- Dependabot proposes Maven, GitHub Actions, and container dependency updates; updates still require tests and human review.
- Production-like deployment is restricted to `main`, explicit opt-in, scoped Jenkins credentials, and a named human approval group.

## Secrets

No credential belongs in Git, an image layer, a Kustomize ConfigMap, a command-line argument recorded by CI, or an AI prompt. Local workflows accept disposable values through environment variables. `kubernetes/secret.example.yaml` documents only required keys and is not deployable through any checked-in Kustomization.

A production platform should inject secrets from its approved external secret manager into Jenkins and Kubernetes, rotate them independently of application images, limit access by environment, and audit reads. The example does not pretend that base64-encoded Kubernetes Secret data is encryption.

## Dependency and image response

Pinned versions improve reproducibility but do not eliminate vulnerabilities. Dependabot opens reviewable upgrades; Trivy gates known high-impact findings. A triage exception must identify the CVE, exploitability, owner, compensating control, and expiry. Disabling the scanner or using an unbounded ignore file is not an acceptable fix.

Base image updates rebuild the full image, rerun the API and container smoke tests, and produce a new immutable digest. Production rollback refers to a previously scanned digest rather than a mutable `latest` tag.

## Production gaps intentionally left external

TLS termination, network policy, admission policy/signature enforcement, external secret management, SSO/RBAC, backup encryption, and central log retention depend on the target platform. Their integration points are documented, but fake local substitutes would overstate this repository's assurance.
