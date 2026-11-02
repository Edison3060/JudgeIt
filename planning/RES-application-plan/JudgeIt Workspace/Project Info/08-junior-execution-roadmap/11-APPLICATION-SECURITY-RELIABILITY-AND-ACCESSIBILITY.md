# Phase 11 — Application security, reliability and accessibility

**Prerequisite:** Phase 10 signed off. **Exit gate:** Prove JudgeIt can withstand hostile files, concurrency and service failures without evidence corruption.

**Important:** JudgeIt currently has planning docs and limited Compose/Caddy scaffolding, **no backend/frontend application source**. All below are future work. Paths labeled proposed do not exist yet; settle product/contract decisions before implementing them.

### JR-201 — Confirm Import attack surface prerequisites

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/web/ImportController.java and malicious JSON fixtures` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `proposed backend/src/main/java/io/muzoo/ssc/judgeit/web/ImportController.java and malicious JSON fixtures`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Static analysis success is not equivalent to runtime security or backup recovery.

### JR-202 — Specify Import attack surface contract

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/web/ImportController.java and malicious JSON fixtures` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: Bound upload, nested JSON, Unicode, Markdown, ZIP if later chosen and import processing time. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Static analysis success is not equivalent to runtime security or backup recovery.

### JR-203 — Implement Import attack surface slice

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/web/ImportController.java and malicious JSON fixtures` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `proposed backend/src/main/java/io/muzoo/ssc/judgeit/web/ImportController.java and malicious JSON fixtures` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Static analysis success is not equivalent to runtime security or backup recovery.

### JR-204 — Demonstrate Import attack surface valid flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/web/ImportController.java and malicious JSON fixtures` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: Valid capped file ingests with stable resource use under stress fixture. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Static analysis success is not equivalent to runtime security or backup recovery.

### JR-205 — Reject Import attack surface hostile or failure flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/web/ImportController.java and malicious JSON fixtures` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: Billion-laughs-like nesting, traversal and massive file rejected before writes. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Static analysis success is not equivalent to runtime security or backup recovery.

### JR-206 — Confirm Authorization and CSRF matrix prerequisites

- **Where:** `proposed backend/src/test integration HTTP suites` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `proposed backend/src/test integration HTTP suites`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Static analysis success is not equivalent to runtime security or backup recovery.

### JR-207 — Specify Authorization and CSRF matrix contract

- **Where:** `proposed backend/src/test integration HTTP suites` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: Cover tenant IDOR/BOLA, all mutation routes, import/export privilege, CSRF and rate limits. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Static analysis success is not equivalent to runtime security or backup recovery.

### JR-208 — Implement Authorization and CSRF matrix slice

- **Where:** `proposed backend/src/test integration HTTP suites` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `proposed backend/src/test integration HTTP suites` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Static analysis success is not equivalent to runtime security or backup recovery.

### JR-209 — Demonstrate Authorization and CSRF matrix valid flow

- **Where:** `proposed backend/src/test integration HTTP suites` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: Tests document 200/201/4xx behavior for each role and resource owner. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Static analysis success is not equivalent to runtime security or backup recovery.

### JR-210 — Reject Authorization and CSRF matrix hostile or failure flow

- **Where:** `proposed backend/src/test integration HTTP suites` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: Cross-tenant read, missing CSRF and excessive import calls produce no data change. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Static analysis success is not equivalent to runtime security or backup recovery.

### JR-211 — Confirm Backup, rollback and audit retention prerequisites

- **Where:** `proposed JudgeIt/docs/operations and database/backup scripts` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `proposed JudgeIt/docs/operations and database/backup scripts`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Static analysis success is not equivalent to runtime security or backup recovery.

### JR-212 — Specify Backup, rollback and audit retention contract

- **Where:** `proposed JudgeIt/docs/operations and database/backup scripts` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: Define backup retention, restore, redaction, immutable import audit and Flyway migration rollback. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Static analysis success is not equivalent to runtime security or backup recovery.

### JR-213 — Implement Backup, rollback and audit retention slice

- **Where:** `proposed JudgeIt/docs/operations and database/backup scripts` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `proposed JudgeIt/docs/operations and database/backup scripts` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Static analysis success is not equivalent to runtime security or backup recovery.

### JR-214 — Demonstrate Backup, rollback and audit retention valid flow

- **Where:** `proposed JudgeIt/docs/operations and database/backup scripts` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: Restore synthetic tenant, source evidence, findings and report snapshots in isolated DB. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Static analysis success is not equivalent to runtime security or backup recovery.

### JR-215 — Reject Backup, rollback and audit retention hostile or failure flow

- **Where:** `proposed JudgeIt/docs/operations and database/backup scripts` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: Partial restore or corrupt import journal detected before serving requests. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Static analysis success is not equivalent to runtime security or backup recovery.

### JR-216 — Confirm Accessible responsive client prerequisites

- **Where:** `proposed frontend/src/styles, components and e2e tests` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `proposed frontend/src/styles, components and e2e tests`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Static analysis success is not equivalent to runtime security or backup recovery.

### JR-217 — Specify Accessible responsive client contract

- **Where:** `proposed frontend/src/styles, components and e2e tests` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: Keyboard, labels, focus, contrast, empty/error states, report accessibility and responsive layouts are gated. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Static analysis success is not equivalent to runtime security or backup recovery.

### JR-218 — Implement Accessible responsive client slice

- **Where:** `proposed frontend/src/styles, components and e2e tests` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `proposed frontend/src/styles, components and e2e tests` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Static analysis success is not equivalent to runtime security or backup recovery.

### JR-219 — Demonstrate Accessible responsive client valid flow

- **Where:** `proposed frontend/src/styles, components and e2e tests` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: Browser smoke completes import→review→finding→report at mobile/desktop widths. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Static analysis success is not equivalent to runtime security or backup recovery.

### JR-220 — Reject Accessible responsive client hostile or failure flow

- **Where:** `proposed frontend/src/styles, components and e2e tests` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: Screen-reader focus trap, inaccessible errors or falsely successful export blocks gate. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Static analysis success is not equivalent to runtime security or backup recovery.

## Phase exit and rollback

Prove JudgeIt can withstand hostile files, concurrency and service failures without evidence corruption. Re-run affected prior phase tests; write an approved handoff with schema changes, failure cases and recovery path. Do not bypass a pending decision by guessing.
