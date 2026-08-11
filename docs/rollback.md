# Deployment rollback runbook

This runbook applies to an already reviewed release whose API and schema follow the additive compatibility rules in `modernization-strategy.md`. It does not authorize an agent or engineer to bypass the environment's incident or approval process.

## Preconditions

- Identify the failed immutable image tag/digest and the last known-good digest from the deployment record.
- Confirm the last known-good application can run against the current Flyway schema. Never assume image rollback reverses data or schema.
- Preserve correlation IDs, alert timestamps, current Deployment YAML, pod logs, and rollout history.
- Obtain the environment's required human approval and credential scope.

## Roll back

If the prior ReplicaSet still exists and its image digest is confirmed:

```bash
kubectl rollout history deployment/policy-api
kubectl rollout undo deployment/policy-api --to-revision=<known-good-revision>
kubectl rollout status deployment/policy-api --timeout=300s
```

If rollout history is unavailable, set the reviewed immutable digest explicitly:

```bash
kubectl set image deployment/policy-api \
  policy-api=registry.example.invalid/modernization/policy-api@sha256:<known-good-digest>
kubectl rollout status deployment/policy-api --timeout=300s
```

Do not use `latest`, rebuild the old Git commit, delete pods as a substitute for changing desired state, or roll back a migration destructively during application recovery.

## Closed-loop verification

1. Confirm all desired replicas are ready and the Deployment observed generation is current.
2. Check `/actuator/health/readiness` and the products/quote smoke path.
3. Search structured logs by the incident and smoke-test correlation IDs.
4. Verify the triggering error and latency indicators recover; readiness alone is insufficient.
5. Record approver, commands, revision/digest, timestamps, result, and any data reconciliation required.

If the previous image cannot read the current schema, stop and use the approved forward-fix/data-recovery plan. An image rollback that corrupts or hides new data is not a successful rollback.
