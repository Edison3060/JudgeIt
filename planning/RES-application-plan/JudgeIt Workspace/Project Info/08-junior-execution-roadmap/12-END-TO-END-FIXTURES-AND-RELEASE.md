# Phase 12 — End-to-end fixtures and release

**Prerequisite:** Phase 11 signed off. **Exit gate:** End only after actual producer fixture, consumer contract, security and deployment checks pass.

**Important:** JudgeIt currently has planning docs and limited Compose/Caddy scaffolding, **no backend/frontend application source**. All below are future work. Paths labeled proposed do not exist yet; settle product/contract decisions before implementing them.

### JR-221 — Confirm PLogIt → JudgeIt authentic fixture prerequisites

- **Where:** `canonical PLogIt export tests and JudgeIt import integration suite` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `canonical PLogIt export tests and JudgeIt import integration suite`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not mark release DONE because source or a successful build exists.

### JR-222 — Specify PLogIt → JudgeIt authentic fixture contract

- **Where:** `canonical PLogIt export tests and JudgeIt import integration suite` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: Real legacy approved/exported JSON is first integration input; explicitly report absent states/media. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not mark release DONE because source or a successful build exists.

### JR-223 — Implement PLogIt → JudgeIt authentic fixture slice

- **Where:** `canonical PLogIt export tests and JudgeIt import integration suite` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `canonical PLogIt export tests and JudgeIt import integration suite` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not mark release DONE because source or a successful build exists.

### JR-224 — Demonstrate PLogIt → JudgeIt authentic fixture valid flow

- **Where:** `canonical PLogIt export tests and JudgeIt import integration suite` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: Producer fixture imports with retained UUID and visible missing-media warning. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not mark release DONE because source or a successful build exists.

### JR-225 — Reject PLogIt → JudgeIt authentic fixture hostile or failure flow

- **Where:** `canonical PLogIt export tests and JudgeIt import integration suite` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: Tampered, unversioned edge cases, duplicate and cross-tenant file denied or reconciled. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not mark release DONE because source or a successful build exists.

### JR-226 — Confirm JudgeIt → PatchIt contract fixture prerequisites

- **Where:** `proposed remediation-tasks JSON and PatchIt importer suite` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `proposed remediation-tasks JSON and PatchIt importer suite`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not mark release DONE because source or a successful build exists.

### JR-227 — Specify JudgeIt → PatchIt contract fixture contract

- **Where:** `proposed remediation-tasks JSON and PatchIt importer suite` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: Producer fixture validated against signed schema; downstream importer may remain BLOCKED until built. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not mark release DONE because source or a successful build exists.

### JR-228 — Implement JudgeIt → PatchIt contract fixture slice

- **Where:** `proposed remediation-tasks JSON and PatchIt importer suite` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `proposed remediation-tasks JSON and PatchIt importer suite` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not mark release DONE because source or a successful build exists.

### JR-229 — Demonstrate JudgeIt → PatchIt contract fixture valid flow

- **Where:** `proposed remediation-tasks JSON and PatchIt importer suite` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: Export sample containing finding, asset, vector and SLA passes schema and consumer tests. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not mark release DONE because source or a successful build exists.

### JR-230 — Reject JudgeIt → PatchIt contract fixture hostile or failure flow

- **Where:** `proposed remediation-tasks JSON and PatchIt importer suite` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: Repeated import and unknown version do not create duplicate tickets. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not mark release DONE because source or a successful build exists.

### JR-231 — Confirm Full CI and deployment gates prerequisites

- **Where:** `proposed backend tests, frontend tests, .github/workflows/ci.yml and Docker` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `proposed backend tests, frontend tests, .github/workflows/ci.yml and Docker`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not mark release DONE because source or a successful build exists.

### JR-232 — Specify Full CI and deployment gates contract

- **Where:** `proposed backend tests, frontend tests, .github/workflows/ci.yml and Docker` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: Maven, npm lint/build/test, Semgrep, Trivy, integration/HTTP gates and secure runtime must all pass. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not mark release DONE because source or a successful build exists.

### JR-233 — Implement Full CI and deployment gates slice

- **Where:** `proposed backend tests, frontend tests, .github/workflows/ci.yml and Docker` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `proposed backend tests, frontend tests, .github/workflows/ci.yml and Docker` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not mark release DONE because source or a successful build exists.

### JR-234 — Demonstrate Full CI and deployment gates valid flow

- **Where:** `proposed backend tests, frontend tests, .github/workflows/ci.yml and Docker` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: Run tests at same commit SHA, verify startup and private HTTPS on authorized environment. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not mark release DONE because source or a successful build exists.

### JR-235 — Reject Full CI and deployment gates hostile or failure flow

- **Where:** `proposed backend tests, frontend tests, .github/workflows/ci.yml and Docker` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: Scanner failure, missing secrets or unhealthy deployment fail closed. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not mark release DONE because source or a successful build exists.

### JR-236 — Confirm Release evidence and handoff prerequisites

- **Where:** `JudgeIt Workspace/Project Info/HANDOFF.md and progress tracker` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `JudgeIt Workspace/Project Info/HANDOFF.md and progress tracker`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not mark release DONE because source or a successful build exists.

### JR-237 — Specify Release evidence and handoff contract

- **Where:** `JudgeIt Workspace/Project Info/HANDOFF.md and progress tracker` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: Record accepted JR, branch SHA, schema versions, fixtures, migrations, unresolved decisions, rollback and safe next task. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not mark release DONE because source or a successful build exists.

### JR-238 — Implement Release evidence and handoff slice

- **Where:** `JudgeIt Workspace/Project Info/HANDOFF.md and progress tracker` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `JudgeIt Workspace/Project Info/HANDOFF.md and progress tracker` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not mark release DONE because source or a successful build exists.

### JR-239 — Demonstrate Release evidence and handoff valid flow

- **Where:** `JudgeIt Workspace/Project Info/HANDOFF.md and progress tracker` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: Fresh builder can reproduce launch and handoff using documentation alone. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not mark release DONE because source or a successful build exists.

### JR-240 — Reject Release evidence and handoff hostile or failure flow

- **Where:** `JudgeIt Workspace/Project Info/HANDOFF.md and progress tracker` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: No actual producer payload, privacy sign-off or operational proof means BLOCKED. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not mark release DONE because source or a successful build exists.

## Phase exit and rollback

End only after actual producer fixture, consumer contract, security and deployment checks pass. Re-run affected prior phase tests; write an approved handoff with schema changes, failure cases and recovery path. Do not bypass a pending decision by guessing.
