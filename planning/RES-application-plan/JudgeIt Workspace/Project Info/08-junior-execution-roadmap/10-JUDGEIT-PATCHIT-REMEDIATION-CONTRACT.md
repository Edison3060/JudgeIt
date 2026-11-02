# Phase 10 — JudgeIt → PatchIt remediation contract

**Prerequisite:** Phase 09 signed off. **Exit gate:** Publish producer-owned versioned tasks with enough stable asset references and SLA history.

**Important:** JudgeIt currently has planning docs and limited Compose/Caddy scaffolding, **no backend/frontend application source**. All below are future work. Paths labeled proposed do not exist yet; settle product/contract decisions before implementing them.

### JR-181 — Confirm Producer JSON schema prerequisites

- **Where:** `proposed JudgeIt/contracts/remediation-tasks.schema.json` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `proposed JudgeIt/contracts/remediation-tasks.schema.json`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not fabricate PatchIt's asset identity or claim an unbuilt consumer has passed integration.

### JR-182 — Specify Producer JSON schema contract

- **Where:** `proposed JudgeIt/contracts/remediation-tasks.schema.json` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: Define version, exportId, generatedAt, tenant/source namespace, finding UUID, sourceLogIds and validation policy. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not fabricate PatchIt's asset identity or claim an unbuilt consumer has passed integration.

### JR-183 — Implement Producer JSON schema slice

- **Where:** `proposed JudgeIt/contracts/remediation-tasks.schema.json` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `proposed JudgeIt/contracts/remediation-tasks.schema.json` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not fabricate PatchIt's asset identity or claim an unbuilt consumer has passed integration.

### JR-184 — Demonstrate Producer JSON schema valid flow

- **Where:** `proposed JudgeIt/contracts/remediation-tasks.schema.json` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: Generate valid and invalid fixtures and validate with JSON Schema 2020-12. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not fabricate PatchIt's asset identity or claim an unbuilt consumer has passed integration.

### JR-185 — Reject Producer JSON schema hostile or failure flow

- **Where:** `proposed JudgeIt/contracts/remediation-tasks.schema.json` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: Unknown schemaVersion, malformed UUID, oversized array and nonfinite score rejected. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not fabricate PatchIt's asset identity or claim an unbuilt consumer has passed integration.

### JR-186 — Confirm Asset/finding cardinality prerequisites

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/RemediationExportService.java and domain mapping` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/RemediationExportService.java and domain mapping`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not fabricate PatchIt's asset identity or claim an unbuilt consumer has passed integration.

### JR-187 — Specify Asset/finding cardinality contract

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/RemediationExportService.java and domain mapping` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: Agree ticket-per-finding-per-asset or alternative with PatchIt; carry stable asset keys and finding provenance. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not fabricate PatchIt's asset identity or claim an unbuilt consumer has passed integration.

### JR-188 — Implement Asset/finding cardinality slice

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/RemediationExportService.java and domain mapping` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/RemediationExportService.java and domain mapping` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not fabricate PatchIt's asset identity or claim an unbuilt consumer has passed integration.

### JR-189 — Demonstrate Asset/finding cardinality valid flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/RemediationExportService.java and domain mapping` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: One finding across two assets exports according to approved consumer contract. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not fabricate PatchIt's asset identity or claim an unbuilt consumer has passed integration.

### JR-190 — Reject Asset/finding cardinality hostile or failure flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/RemediationExportService.java and domain mapping` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: Ambiguous asset identity or duplicate source key flagged instead of silently merged. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not fabricate PatchIt's asset identity or claim an unbuilt consumer has passed integration.

### JR-191 — Confirm Score, priority and SLA serialization prerequisites

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/web/dto/RemediationTaskExport.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `proposed backend/src/main/java/io/muzoo/ssc/judgeit/web/dto/RemediationTaskExport.java`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not fabricate PatchIt's asset identity or claim an unbuilt consumer has passed integration.

### JR-192 — Specify Score, priority and SLA serialization contract

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/web/dto/RemediationTaskExport.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: Export CVSS version/vector, priority rationale, remediation guidance, dueAt and policy version consistently. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not fabricate PatchIt's asset identity or claim an unbuilt consumer has passed integration.

### JR-193 — Implement Score, priority and SLA serialization slice

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/web/dto/RemediationTaskExport.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `proposed backend/src/main/java/io/muzoo/ssc/judgeit/web/dto/RemediationTaskExport.java` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not fabricate PatchIt's asset identity or claim an unbuilt consumer has passed integration.

### JR-194 — Demonstrate Score, priority and SLA serialization valid flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/web/dto/RemediationTaskExport.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: Round-trip importer fixture preserves exact severity, references and deadlines. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not fabricate PatchIt's asset identity or claim an unbuilt consumer has passed integration.

### JR-195 — Reject Score, priority and SLA serialization hostile or failure flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/web/dto/RemediationTaskExport.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: Missing mandatory scoring field or timezone invalidates export. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not fabricate PatchIt's asset identity or claim an unbuilt consumer has passed integration.

### JR-196 — Confirm Finalized-only export and audit prerequisites

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/RemediationExportService.java and frontend/src/pages/ExportRemediation.tsx` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/RemediationExportService.java and frontend/src/pages/ExportRemediation.tsx`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not fabricate PatchIt's asset identity or claim an unbuilt consumer has passed integration.

### JR-197 — Specify Finalized-only export and audit contract

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/RemediationExportService.java and frontend/src/pages/ExportRemediation.tsx` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: Limit export to approved finalized findings and authorized role; make repeated exports identifiable. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not fabricate PatchIt's asset identity or claim an unbuilt consumer has passed integration.

### JR-198 — Implement Finalized-only export and audit slice

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/RemediationExportService.java and frontend/src/pages/ExportRemediation.tsx` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/RemediationExportService.java and frontend/src/pages/ExportRemediation.tsx` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not fabricate PatchIt's asset identity or claim an unbuilt consumer has passed integration.

### JR-199 — Demonstrate Finalized-only export and audit valid flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/RemediationExportService.java and frontend/src/pages/ExportRemediation.tsx` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: Lead exports and audit records exact finding revision, count, exportId and hash. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not fabricate PatchIt's asset identity or claim an unbuilt consumer has passed integration.

### JR-200 — Reject Finalized-only export and audit hostile or failure flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/RemediationExportService.java and frontend/src/pages/ExportRemediation.tsx` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: Nonlead, mixed tenant, stale revision and duplicate download cannot mutate finding silently. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not fabricate PatchIt's asset identity or claim an unbuilt consumer has passed integration.

## Phase exit and rollback

Publish producer-owned versioned tasks with enough stable asset references and SLA history. Re-run affected prior phase tests; write an approved handoff with schema changes, failure cases and recovery path. Do not bypass a pending decision by guessing.
