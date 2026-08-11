# Governed AI-assisted SDLC

Coding agents are engineering accelerators in this repository. They can shorten discovery, implementation, testing, documentation, and troubleshooting loops; they are not production authorities.

```mermaid
flowchart LR
  R[Requirement] --> A[AI-assisted analysis]
  A --> P[Implementation plan]
  P --> HR[Human scope review]
  HR --> I[Scoped implementation]
  I --> T[Automated tests]
  T --> S[Static and security gates]
  S --> PR[Pull request]
  PR --> CR[Human code review]
  CR --> CI[CI/CD]
  CI --> PA[Human production approval]
```

## Permitted assistance

Agents may analyze repository structure and legacy behavior, propose scoped plans, implement reviewed changes, generate or improve tests, refactor without changing characterized behavior, update documentation, assist review, and investigate CI/CD failures.

Agents must not independently deploy to production, bypass tests or review, modify production credentials, approve their own changes, weaken security controls, broaden scope without approval, or treat generated output as evidence that a system actually ran.

Repository governance rules define the scope of work that compatible coding agents may perform. The Jenkins production-like stage additionally enforces branch, explicit parameter, credentials scope, and named-human approval controls; a prompt cannot bypass those gates.

## Traceability

Every assisted change should leave normal engineering evidence:

| Record | Expected evidence |
| --- | --- |
| Requirement | Issue or accepted task with scope and compatibility constraints |
| Agent analysis | Short plan, assumptions, affected boundary, and example prompts where useful |
| Implementation | Human-readable diff and Conventional Commit |
| Verification | Re-runnable commands, test reports, scan results, and rendered manifests |
| Review | Human reviewer decision; agent review is advisory |
| Deployment | Immutable image digest/tag, CI build, environment, approver, and rollout result |

Do not paste credentials, personal data, proprietary code, or raw production records into prompts. Sanitize logs and use correlation IDs rather than request bodies when troubleshooting.

## Example scoped prompts

Prompts are kept small and tied to evidence, for example: “Characterize age-band boundaries in `LegacyPremiumCalculator` without changing production code,” or “Explain why this Kustomize overlay fails `runAsNonRoot`; do not deploy.” They illustrate working constraints rather than forming a separate prompt-demo collection.

## Human review questions

- Does the diff match the accepted plan and preserve characterized behavior?
- Is every generated claim backed by current tests or runtime evidence?
- Did the agent introduce a new dependency, secret path, deployment capability, or compatibility assumption?
- Can a different engineer reproduce the evidence and rollback safely?
