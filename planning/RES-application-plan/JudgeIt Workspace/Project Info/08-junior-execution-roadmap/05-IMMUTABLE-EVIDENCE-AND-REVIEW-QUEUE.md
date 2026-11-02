# Phase 05 — Immutable evidence and review queue

**Prerequisite:** Phase 04 signed off. **Exit gate:** Keep source evidence unchanged while auditors form judgments in separate records.

**Important:** JudgeIt currently has planning docs and limited Compose/Caddy scaffolding, **no backend/frontend application source**. All below are future work. Paths labeled proposed do not exist yet; settle product/contract decisions before implementing them.

### JR-081 — Confirm Read-only source log model prerequisites

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/SourceEvidence.java and web/EvidenceController.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/SourceEvidence.java and web/EvidenceController.java`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never overwrite a pentester's source Markdown or attachment metadata during review.

### JR-082 — Specify Read-only source log model contract

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/SourceEvidence.java and web/EvidenceController.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: Original log UUID, title, target, raw Markdown, source timestamps and reviewState remain immutable. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never overwrite a pentester's source Markdown or attachment metadata during review.

### JR-083 — Implement Read-only source log model slice

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/SourceEvidence.java and web/EvidenceController.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/SourceEvidence.java and web/EvidenceController.java` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never overwrite a pentester's source Markdown or attachment metadata during review.

### JR-084 — Demonstrate Read-only source log model valid flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/SourceEvidence.java and web/EvidenceController.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: Evidence detail matches imported JSON byte-equivalent canonical fields. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never overwrite a pentester's source Markdown or attachment metadata during review.

### JR-085 — Reject Read-only source log model hostile or failure flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/SourceEvidence.java and web/EvidenceController.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: PUT/PATCH on source evidence by auditor denied; edited finding leaves evidence unchanged. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never overwrite a pentester's source Markdown or attachment metadata during review.

### JR-086 — Confirm Evidence sanitation and display prerequisites

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/EvidenceRenderService.java and frontend/src/pages/EvidenceDetail.tsx` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/EvidenceRenderService.java and frontend/src/pages/EvidenceDetail.tsx`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never overwrite a pentester's source Markdown or attachment metadata during review.

### JR-087 — Specify Evidence sanitation and display contract

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/EvidenceRenderService.java and frontend/src/pages/EvidenceDetail.tsx` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: Render untrusted Markdown safely with no script execution; label absent media as metadata only. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never overwrite a pentester's source Markdown or attachment metadata during review.

### JR-088 — Implement Evidence sanitation and display slice

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/EvidenceRenderService.java and frontend/src/pages/EvidenceDetail.tsx` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/EvidenceRenderService.java and frontend/src/pages/EvidenceDetail.tsx` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never overwrite a pentester's source Markdown or attachment metadata during review.

### JR-089 — Demonstrate Evidence sanitation and display valid flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/EvidenceRenderService.java and frontend/src/pages/EvidenceDetail.tsx` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: Text, code blocks and links display as inert sanitized content on browser. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never overwrite a pentester's source Markdown or attachment metadata during review.

### JR-090 — Reject Evidence sanitation and display hostile or failure flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/EvidenceRenderService.java and frontend/src/pages/EvidenceDetail.tsx` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: XSS event-handler payload and unsafe URL cannot execute. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never overwrite a pentester's source Markdown or attachment metadata during review.

### JR-091 — Confirm Review queue and disposition prerequisites

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/ReviewQueueService.java and frontend/src/pages/ReviewQueue.tsx` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/ReviewQueueService.java and frontend/src/pages/ReviewQueue.tsx`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never overwrite a pentester's source Markdown or attachment metadata during review.

### JR-092 — Specify Review queue and disposition contract

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/ReviewQueueService.java and frontend/src/pages/ReviewQueue.tsx` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: Auditor can mark imported item reviewed, linked, not actionable or pending while retaining immutable original. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never overwrite a pentester's source Markdown or attachment metadata during review.

### JR-093 — Implement Review queue and disposition slice

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/ReviewQueueService.java and frontend/src/pages/ReviewQueue.tsx` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/ReviewQueueService.java and frontend/src/pages/ReviewQueue.tsx` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never overwrite a pentester's source Markdown or attachment metadata during review.

### JR-094 — Demonstrate Review queue and disposition valid flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/ReviewQueueService.java and frontend/src/pages/ReviewQueue.tsx` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: Filter queue, record disposition actor/date and reopen item by authorized reviewer. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never overwrite a pentester's source Markdown or attachment metadata during review.

### JR-095 — Reject Review queue and disposition hostile or failure flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/ReviewQueueService.java and frontend/src/pages/ReviewQueue.tsx` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: Unknown state and unauthorized reviewer cannot create hidden disposition. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never overwrite a pentester's source Markdown or attachment metadata during review.

### JR-096 — Confirm Evidence-to-finding association prerequisites

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/FindingEvidenceLink.java and repository` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/FindingEvidenceLink.java and repository`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never overwrite a pentester's source Markdown or attachment metadata during review.

### JR-097 — Specify Evidence-to-finding association contract

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/FindingEvidenceLink.java and repository` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: Approved many-to-many relation allows one source log to support multiple findings and vice versa, with tenant-safe references. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never overwrite a pentester's source Markdown or attachment metadata during review.

### JR-098 — Implement Evidence-to-finding association slice

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/FindingEvidenceLink.java and repository` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/FindingEvidenceLink.java and repository` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never overwrite a pentester's source Markdown or attachment metadata during review.

### JR-099 — Demonstrate Evidence-to-finding association valid flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/FindingEvidenceLink.java and repository` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: Link two source logs to finding and verify original UUIDs on detail. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never overwrite a pentester's source Markdown or attachment metadata during review.

### JR-100 — Reject Evidence-to-finding association hostile or failure flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/FindingEvidenceLink.java and repository` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: Cross-tenant link or duplicate association rejected without orphan rows. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Never overwrite a pentester's source Markdown or attachment metadata during review.

## Phase exit and rollback

Keep source evidence unchanged while auditors form judgments in separate records. Re-run affected prior phase tests; write an approved handoff with schema changes, failure cases and recovery path. Do not bypass a pending decision by guessing.
