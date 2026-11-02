# Phase 01 — Requirements and approved interface baseline

**Prerequisite:** Product scope and source baseline are read. **Exit gate:** Resolve user-owned product boundaries, tenancy and legacy producer contract before implementing features.

**Important:** JudgeIt currently has planning docs and limited Compose/Caddy scaffolding, **no backend/frontend application source**. All below are future work. Paths labeled proposed do not exist yet; settle product/contract decisions before implementing them.

### JR-001 — Confirm User and role taxonomy prerequisites

- **Where:** `JudgeIt - Product Spec.md and Suite - To Be Scoped.md` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `JudgeIt - Product Spec.md and Suite - To Be Scoped.md`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never invent a tenant model, evidence policy or schema by treating a first-pass proposal as approved.

### JR-002 — Specify User and role taxonomy contract

- **Where:** `JudgeIt - Product Spec.md and Suite - To Be Scoped.md` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: Agree auditor, lead, viewer, client and tenant access model; roles are server-enforced. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never invent a tenant model, evidence policy or schema by treating a first-pass proposal as approved.

### JR-003 — Implement User and role taxonomy slice

- **Where:** `JudgeIt - Product Spec.md and Suite - To Be Scoped.md` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `JudgeIt - Product Spec.md and Suite - To Be Scoped.md` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never invent a tenant model, evidence policy or schema by treating a first-pass proposal as approved.

### JR-004 — Demonstrate User and role taxonomy valid flow

- **Where:** `JudgeIt - Product Spec.md and Suite - To Be Scoped.md` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: Owner signs role matrix for import, review, score, export and administrative actions. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never invent a tenant model, evidence policy or schema by treating a first-pass proposal as approved.

### JR-005 — Reject User and role taxonomy hostile or failure flow

- **Where:** `JudgeIt - Product Spec.md and Suite - To Be Scoped.md` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: Unknown user role cannot perform a privileged operation. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never invent a tenant model, evidence policy or schema by treating a first-pass proposal as approved.

### JR-006 — Confirm Standalone data ownership prerequisites

- **Where:** `Suite - Master Spec.md and proposed architecture decision log` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `Suite - Master Spec.md and proposed architecture decision log`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never invent a tenant model, evidence policy or schema by treating a first-pass proposal as approved.

### JR-007 — Specify Standalone data ownership contract

- **Where:** `Suite - Master Spec.md and proposed architecture decision log` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: JudgeIt owns its database and findings, not PLogIt storage, PatchIt tickets or GaugeIt metrics. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never invent a tenant model, evidence policy or schema by treating a first-pass proposal as approved.

### JR-008 — Implement Standalone data ownership slice

- **Where:** `Suite - Master Spec.md and proposed architecture decision log` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `Suite - Master Spec.md and proposed architecture decision log` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never invent a tenant model, evidence policy or schema by treating a first-pass proposal as approved.

### JR-009 — Demonstrate Standalone data ownership valid flow

- **Where:** `Suite - Master Spec.md and proposed architecture decision log` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: Architecture diagram shows only offline import/export JSON and explicitly isolated DB credentials. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never invent a tenant model, evidence policy or schema by treating a first-pass proposal as approved.

### JR-010 — Reject Standalone data ownership hostile or failure flow

- **Where:** `Suite - Master Spec.md and proposed architecture decision log` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: Design review rejects runtime PLogIt REST calls and cross-app DB joins. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never invent a tenant model, evidence policy or schema by treating a first-pass proposal as approved.

### JR-011 — Confirm Real PLogIt JSON baseline prerequisites

- **Where:** `Suite - Handoff Contracts and Evidence.md and canonical PLogIt JsonReportStrategy.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `Suite - Handoff Contracts and Evidence.md and canonical PLogIt JsonReportStrategy.java`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never invent a tenant model, evidence policy or schema by treating a first-pass proposal as approved.

### JR-012 — Specify Real PLogIt JSON baseline contract

- **Where:** `Suite - Handoff Contracts and Evidence.md and canonical PLogIt JsonReportStrategy.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: Legacy payload has unversioned engagement metadata, selected approved/exported logs, UUIDs and attachmentFilenames. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never invent a tenant model, evidence policy or schema by treating a first-pass proposal as approved.

### JR-013 — Implement Real PLogIt JSON baseline slice

- **Where:** `Suite - Handoff Contracts and Evidence.md and canonical PLogIt JsonReportStrategy.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `Suite - Handoff Contracts and Evidence.md and canonical PLogIt JsonReportStrategy.java` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never invent a tenant model, evidence policy or schema by treating a first-pass proposal as approved.

### JR-014 — Demonstrate Real PLogIt JSON baseline valid flow

- **Where:** `Suite - Handoff Contracts and Evidence.md and canonical PLogIt JsonReportStrategy.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: Read actual producer-generated JSON including empty, multi-log and nullable samples. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never invent a tenant model, evidence policy or schema by treating a first-pass proposal as approved.

### JR-015 — Reject Real PLogIt JSON baseline hostile or failure flow

- **Where:** `Suite - Handoff Contracts and Evidence.md and canonical PLogIt JsonReportStrategy.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: Do not infer complete evidence bytes, all log states or immutable attachment hash. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never invent a tenant model, evidence policy or schema by treating a first-pass proposal as approved.

### JR-016 — Confirm Decisions and priority register prerequisites

- **Where:** `JudgeIt - Planning Questions.md and Suite - To Be Scoped.md` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `JudgeIt - Planning Questions.md and Suite - To Be Scoped.md`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never invent a tenant model, evidence policy or schema by treating a first-pass proposal as approved.

### JR-017 — Specify Decisions and priority register contract

- **Where:** `JudgeIt - Planning Questions.md and Suite - To Be Scoped.md` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: Decide finding-to-log cardinality, customer namespaces, CVSS handling, SLA calendar and report policy before locking schema. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never invent a tenant model, evidence policy or schema by treating a first-pass proposal as approved.

### JR-018 — Implement Decisions and priority register slice

- **Where:** `JudgeIt - Planning Questions.md and Suite - To Be Scoped.md` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `JudgeIt - Planning Questions.md and Suite - To Be Scoped.md` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never invent a tenant model, evidence policy or schema by treating a first-pass proposal as approved.

### JR-019 — Demonstrate Decisions and priority register valid flow

- **Where:** `JudgeIt - Planning Questions.md and Suite - To Be Scoped.md` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: Decision register labels APPROVED, PROPOSED and BLOCKED with owner and version. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never invent a tenant model, evidence policy or schema by treating a first-pass proposal as approved.

### JR-020 — Reject Decisions and priority register hostile or failure flow

- **Where:** `JudgeIt - Planning Questions.md and Suite - To Be Scoped.md` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: Conflicting decision or unresolved privacy rule prevents dependent migration. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never invent a tenant model, evidence policy or schema by treating a first-pass proposal as approved.

## Phase exit and rollback

Resolve user-owned product boundaries, tenancy and legacy producer contract before implementing features. Re-run affected prior phase tests; write an approved handoff with schema changes, failure cases and recovery path. Do not bypass a pending decision by guessing.
