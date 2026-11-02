# Phase 04 — Legacy PLogIt ingestion and provenance

**Prerequisite:** Phase 03 signed off. **Exit gate:** Import exactly the current producer file with strict validation and visible completeness caveats.

**Important:** JudgeIt currently has planning docs and limited Compose/Caddy scaffolding, **no backend/frontend application source**. All below are future work. Paths labeled proposed do not exist yet; settle product/contract decisions before implementing them.

### JR-061 — Confirm Legacy envelope parser prerequisites

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/ingest/LegacyPLogItParser.java and contracts/fixtures` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `proposed backend/src/main/java/io/muzoo/ssc/judgeit/ingest/LegacyPLogItParser.java and contracts/fixtures`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never silently include absent logs or treat attachment filenames as verified bytes.

### JR-062 — Specify Legacy envelope parser contract

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/ingest/LegacyPLogItParser.java and contracts/fixtures` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: Accept real unversioned top-level engagement fields, logs and nullable values without assuming schemaVersion. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never silently include absent logs or treat attachment filenames as verified bytes.

### JR-063 — Implement Legacy envelope parser slice

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/ingest/LegacyPLogItParser.java and contracts/fixtures` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `proposed backend/src/main/java/io/muzoo/ssc/judgeit/ingest/LegacyPLogItParser.java and contracts/fixtures` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never silently include absent logs or treat attachment filenames as verified bytes.

### JR-064 — Demonstrate Legacy envelope parser valid flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/ingest/LegacyPLogItParser.java and contracts/fixtures` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: Import producer-generated sample with correct engagement metadata and source UUID. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never silently include absent logs or treat attachment filenames as verified bytes.

### JR-065 — Reject Legacy envelope parser hostile or failure flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/ingest/LegacyPLogItParser.java and contracts/fixtures` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: Malformed date, wrong field type, unsupported nested input or truncated JSON rejected. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never silently include absent logs or treat attachment filenames as verified bytes.

### JR-066 — Confirm Source identity and import journal prerequisites

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/ImportService.java and repository/ImportRepository.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/ImportService.java and repository/ImportRepository.java`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never silently include absent logs or treat attachment filenames as verified bytes.

### JR-067 — Specify Source identity and import journal contract

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/ImportService.java and repository/ImportRepository.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: Store tenant, sourceApp, engagementId scope, sourceLogId, content digest and immutable import batch ID. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never silently include absent logs or treat attachment filenames as verified bytes.

### JR-068 — Implement Source identity and import journal slice

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/ImportService.java and repository/ImportRepository.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/ImportService.java and repository/ImportRepository.java` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never silently include absent logs or treat attachment filenames as verified bytes.

### JR-069 — Demonstrate Source identity and import journal valid flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/ImportService.java and repository/ImportRepository.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: Import same genuine fixture twice creates one source record per unique source key. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never silently include absent logs or treat attachment filenames as verified bytes.

### JR-070 — Reject Source identity and import journal hostile or failure flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/ImportService.java and repository/ImportRepository.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: Cross-tenant replay and conflicting re-import content trigger chosen review policy without duplicates. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never silently include absent logs or treat attachment filenames as verified bytes.

### JR-071 — Confirm Safe upload and evidence references prerequisites

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/web/ImportController.java and storage module` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `proposed backend/src/main/java/io/muzoo/ssc/judgeit/web/ImportController.java and storage module`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never silently include absent logs or treat attachment filenames as verified bytes.

### JR-072 — Specify Safe upload and evidence references contract

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/web/ImportController.java and storage module` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: Bound file size, JSON depth and filename; preserve missing-media state and never access producer filesystem. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never silently include absent logs or treat attachment filenames as verified bytes.

### JR-073 — Implement Safe upload and evidence references slice

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/web/ImportController.java and storage module` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `proposed backend/src/main/java/io/muzoo/ssc/judgeit/web/ImportController.java and storage module` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never silently include absent logs or treat attachment filenames as verified bytes.

### JR-074 — Demonstrate Safe upload and evidence references valid flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/web/ImportController.java and storage module` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: Authorized importer gets batch report of accepted logs and missing attachment bytes. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never silently include absent logs or treat attachment filenames as verified bytes.

### JR-075 — Reject Safe upload and evidence references hostile or failure flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/web/ImportController.java and storage module` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: Traversal, script filenames, huge file and invalid token rejected before persistence. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never silently include absent logs or treat attachment filenames as verified bytes.

### JR-076 — Confirm Import UI and audit prerequisites

- **Where:** `proposed frontend/src/pages/Imports.tsx and backend/src/main/java/io/muzoo/ssc/judgeit/service/ImportAuditService.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `proposed frontend/src/pages/Imports.tsx and backend/src/main/java/io/muzoo/ssc/judgeit/service/ImportAuditService.java`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never silently include absent logs or treat attachment filenames as verified bytes.

### JR-077 — Specify Import UI and audit contract

- **Where:** `proposed frontend/src/pages/Imports.tsx and backend/src/main/java/io/muzoo/ssc/judgeit/service/ImportAuditService.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: Present counts, excluded-state caveat, imported source read-only view, validation errors and actor/timestamp. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never silently include absent logs or treat attachment filenames as verified bytes.

### JR-078 — Implement Import UI and audit slice

- **Where:** `proposed frontend/src/pages/Imports.tsx and backend/src/main/java/io/muzoo/ssc/judgeit/service/ImportAuditService.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `proposed frontend/src/pages/Imports.tsx and backend/src/main/java/io/muzoo/ssc/judgeit/service/ImportAuditService.java` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never silently include absent logs or treat attachment filenames as verified bytes.

### JR-079 — Demonstrate Import UI and audit valid flow

- **Where:** `proposed frontend/src/pages/Imports.tsx and backend/src/main/java/io/muzoo/ssc/judgeit/service/ImportAuditService.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: Auditor uploads fixture and sees exact accepted/skipped counts and provenance. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never silently include absent logs or treat attachment filenames as verified bytes.

### JR-080 — Reject Import UI and audit hostile or failure flow

- **Where:** `proposed frontend/src/pages/Imports.tsx and backend/src/main/java/io/muzoo/ssc/judgeit/service/ImportAuditService.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: Partial failure must not masquerade as successful complete ingest. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never silently include absent logs or treat attachment filenames as verified bytes.

## Phase exit and rollback

Import exactly the current producer file with strict validation and visible completeness caveats. Re-run affected prior phase tests; write an approved handoff with schema changes, failure cases and recovery path. Do not bypass a pending decision by guessing.
