# Verification matrix

This matrix records evidence from the local acceptance run on 2026-08-11. It distinguishes executed behavior from configuration that requires an external platform.

| Area | Executed evidence | Result |
| --- | --- | --- |
| Java and static analysis | `./mvnw -B -ntp -Pquality verify` | Java 25 reactor passed: 10 legacy, 3 shared, and 4 API tests; SpotBugs reported no findings |
| PostgreSQL | `./scripts/postgres-integration-test.sh podman` | PostgreSQL 18.4 started on a disposable random port; Flyway migrated an empty schema and all API tests passed |
| OCI runtime | `podman info --format '{{.Host.Security.Rootless}}'` and `./scripts/container-smoke.sh podman enterprise-modernization-lab:test` | Podman reported `rootless=true`; the image ran as UID/GID `10001:10001` with a read-only root filesystem, and health, products, and correlation propagation passed |
| Kubernetes | `./scripts/k8s-local.sh up podman enterprise-modernization-lab:test modernization` | A fresh kind v1.36.1 cluster rolled out the local Kustomize overlay; health, products, and correlation propagation passed. A second run succeeded while the current context remained the offline `eigen` context, proving commands target `kind-modernization` explicitly; the cluster was then deleted |
| Jenkins | Official `jenkins/jenkins:lts-jdk21` with Declarative Pipeline plugins and `/pipeline-model-converter/validate`; production-like manifest rendered with a sample commit SHA | `Jenkinsfile successfully validated.` The release manifest contained only the immutable commit-tag image and no intermediate `1.0.0` image |
| Ansible | syntax check, production-profile `ansible-lint`, and two runs against a disposable Debian container | syntax/lint passed; first run changed 5 tasks and the second changed 0 |
| Filesystem security | `trivy filesystem --scanners vuln,misconfig,secret --severity HIGH,CRITICAL --ignore-unfixed .` | no HIGH/CRITICAL vulnerabilities, Kubernetes/Containerfile misconfigurations, or secrets detected |
| Image security | `./scripts/image-scan.sh podman enterprise-modernization-lab:test` | Alpine packages and the application JAR reported no fixed HIGH/CRITICAL vulnerabilities |
| GitHub workflow | `act -l` plus local execution of the workflow's Maven, ShellCheck, and Kustomize commands | both jobs parse and their commands pass locally; a GitHub-hosted run is external evidence |

## External integration boundary

The Jenkins registry hostname, credential IDs, agent label, kubeconfigs, human approval group, and production-like Kubernetes Secret are deliberate placeholders. The repository does not claim a successful registry push or production deployment. GitHub branch protection and required CODEOWNERS review are repository-admin settings; the pull-request template documents evidence expectations but cannot enforce those settings by itself.

Likewise, TLS termination, external secret management, production RBAC/network policy, image signing, SBOM publication, backups, and centralized observability are target-platform responsibilities listed in the [security model](security.md), not capabilities simulated by this repository.
