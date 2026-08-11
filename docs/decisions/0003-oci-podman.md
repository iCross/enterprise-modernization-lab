# ADR 0003: OCI image with Podman-first verification

Status: Accepted

## Decision

Build a standards-based multi-stage `Containerfile` and verify it with rootless Podman. Run the service as UID/GID 10001 on a read-only filesystem with bounded temporary storage.

## Rationale and consequences

OCI portability supports Docker-compatible workflows while testing the stated Podman target directly. Rootless operation reduces host impact but requires explicit ports, writable mounts, and local VM setup on macOS. A Docker build is useful compatibility evidence but is not recorded as proof of Podman behavior.
