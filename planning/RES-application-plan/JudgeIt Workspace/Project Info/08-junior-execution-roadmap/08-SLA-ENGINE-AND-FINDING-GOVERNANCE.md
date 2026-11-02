# Phase 08 — SLA engine and finding governance

**Prerequisite:** Phase 07 signed off. **Exit gate:** Assign explainable deadlines with policy version, timezone and exemption audit.

**Important:** JudgeIt currently has planning docs and limited Compose/Caddy scaffolding, **no backend/frontend application source**. All below are future work. Paths labeled proposed do not exist yet; settle product/contract decisions before implementing them.

### JR-141 — Confirm SLA policy version model prerequisites

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/SlaPolicy.java and migration` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/SlaPolicy.java and migration`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** A severity badge cannot implicitly start a legal SLA clock without agreed calendar rules.

### JR-142 — Specify SLA policy version model contract

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/SlaPolicy.java and migration` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: Owner approves start event, business-calendar vs elapsed time, severity/priority mapping, holidays and exceptions. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** A severity badge cannot implicitly start a legal SLA clock without agreed calendar rules.

### JR-143 — Implement SLA policy version model slice

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/SlaPolicy.java and migration` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/SlaPolicy.java and migration` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** A severity badge cannot implicitly start a legal SLA clock without agreed calendar rules.

### JR-144 — Demonstrate SLA policy version model valid flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/SlaPolicy.java and migration` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: Persist versioned policy and apply to deterministic timestamp fixture. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** A severity badge cannot implicitly start a legal SLA clock without agreed calendar rules.

### JR-145 — Reject SLA policy version model hostile or failure flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/SlaPolicy.java and migration` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: Unknown policy version or invalid timezone cannot assign due date. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** A severity badge cannot implicitly start a legal SLA clock without agreed calendar rules.

### JR-146 — Confirm Deadline calculation service prerequisites

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/SlaService.java and clock fixtures` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/SlaService.java and clock fixtures`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** A severity badge cannot implicitly start a legal SLA clock without agreed calendar rules.

### JR-147 — Specify Deadline calculation service contract

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/SlaService.java and clock fixtures` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: Derive dueAt from approved event/timezone/calendar with injectable clock and no client override. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** A severity badge cannot implicitly start a legal SLA clock without agreed calendar rules.

### JR-148 — Implement Deadline calculation service slice

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/SlaService.java and clock fixtures` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/SlaService.java and clock fixtures` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** A severity badge cannot implicitly start a legal SLA clock without agreed calendar rules.

### JR-149 — Demonstrate Deadline calculation service valid flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/SlaService.java and clock fixtures` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: Boundary test across weekends, UTC offsets and DST yields approved dueAt. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** A severity badge cannot implicitly start a legal SLA clock without agreed calendar rules.

### JR-150 — Reject Deadline calculation service hostile or failure flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/SlaService.java and clock fixtures` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: Backdated event, overflow and invalid pause cannot generate inconsistent dueAt. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** A severity badge cannot implicitly start a legal SLA clock without agreed calendar rules.

### JR-151 — Confirm Manual exceptions and change audit prerequisites

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/SlaOverride.java and web/SlaController.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/SlaOverride.java and web/SlaController.java`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** A severity badge cannot implicitly start a legal SLA clock without agreed calendar rules.

### JR-152 — Specify Manual exceptions and change audit contract

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/SlaOverride.java and web/SlaController.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: Allow designated lead to extend/reclassify with required reason and immutable original dueAt. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** A severity badge cannot implicitly start a legal SLA clock without agreed calendar rules.

### JR-153 — Implement Manual exceptions and change audit slice

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/SlaOverride.java and web/SlaController.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/SlaOverride.java and web/SlaController.java` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** A severity badge cannot implicitly start a legal SLA clock without agreed calendar rules.

### JR-154 — Demonstrate Manual exceptions and change audit valid flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/SlaOverride.java and web/SlaController.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: Approve extension, store actor, rationale, before/after and current dueAt. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** A severity badge cannot implicitly start a legal SLA clock without agreed calendar rules.

### JR-155 — Reject Manual exceptions and change audit hostile or failure flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/SlaOverride.java and web/SlaController.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: Ordinary auditor cannot silently edit deadline or remove history. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** A severity badge cannot implicitly start a legal SLA clock without agreed calendar rules.

### JR-156 — Confirm SLA UI and export fields prerequisites

- **Where:** `proposed frontend/src/components/SlaPanel.tsx and remediation export DTO` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `proposed frontend/src/components/SlaPanel.tsx and remediation export DTO`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** A severity badge cannot implicitly start a legal SLA clock without agreed calendar rules.

### JR-157 — Specify SLA UI and export fields contract

- **Where:** `proposed frontend/src/components/SlaPanel.tsx and remediation export DTO` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: Show policy version, dueAt, clock status and override rationale; export agreed target deadlines. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** A severity badge cannot implicitly start a legal SLA clock without agreed calendar rules.

### JR-158 — Implement SLA UI and export fields slice

- **Where:** `proposed frontend/src/components/SlaPanel.tsx and remediation export DTO` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `proposed frontend/src/components/SlaPanel.tsx and remediation export DTO` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** A severity badge cannot implicitly start a legal SLA clock without agreed calendar rules.

### JR-159 — Demonstrate SLA UI and export fields valid flow

- **Where:** `proposed frontend/src/components/SlaPanel.tsx and remediation export DTO` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: Finding detail and export agree on dueAt and timezone representation. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** A severity badge cannot implicitly start a legal SLA clock without agreed calendar rules.

### JR-160 — Reject SLA UI and export fields hostile or failure flow

- **Where:** `proposed frontend/src/components/SlaPanel.tsx and remediation export DTO` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: Expired deadline cannot be hidden by client clock or stale snapshot. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** A severity badge cannot implicitly start a legal SLA clock without agreed calendar rules.

## Phase exit and rollback

Assign explainable deadlines with policy version, timezone and exemption audit. Re-run affected prior phase tests; write an approved handoff with schema changes, failure cases and recovery path. Do not bypass a pending decision by guessing.
