# Phase 06 — Finding authoring and lifecycle

**Prerequisite:** Phase 05 signed off. **Exit gate:** Turn evidence into defensible finding records without conflating source and interpretation.

**Important:** JudgeIt currently has planning docs and limited Compose/Caddy scaffolding, **no backend/frontend application source**. All below are future work. Paths labeled proposed do not exist yet; settle product/contract decisions before implementing them.

### JR-101 — Confirm Finding entity and stable IDs prerequisites

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/Finding.java and migration` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/Finding.java and migration`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** The reviewer must never edit source evidence or use severity as the only finding identity.

### JR-102 — Specify Finding entity and stable IDs contract

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/Finding.java and migration` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: Finding has own UUID, tenant, title, description, impact, remediation, status and separate sourceLogIds. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** The reviewer must never edit source evidence or use severity as the only finding identity.

### JR-103 — Implement Finding entity and stable IDs slice

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/Finding.java and migration` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/Finding.java and migration` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** The reviewer must never edit source evidence or use severity as the only finding identity.

### JR-104 — Demonstrate Finding entity and stable IDs valid flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/Finding.java and migration` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: Create finding linked to source evidence, save and re-read stable ID. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** The reviewer must never edit source evidence or use severity as the only finding identity.

### JR-105 — Reject Finding entity and stable IDs hostile or failure flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/Finding.java and migration` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: Duplicate client request does not produce accidental duplicate finding. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** The reviewer must never edit source evidence or use severity as the only finding identity.

### JR-106 — Confirm Finding create/edit permissions prerequisites

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/FindingService.java and web/FindingController.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/FindingService.java and web/FindingController.java`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** The reviewer must never edit source evidence or use severity as the only finding identity.

### JR-107 — Specify Finding create/edit permissions contract

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/FindingService.java and web/FindingController.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: Role-restricted create, edit, list and read validate authorized tenant and optimistic version. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** The reviewer must never edit source evidence or use severity as the only finding identity.

### JR-108 — Implement Finding create/edit permissions slice

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/FindingService.java and web/FindingController.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/FindingService.java and web/FindingController.java` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** The reviewer must never edit source evidence or use severity as the only finding identity.

### JR-109 — Demonstrate Finding create/edit permissions valid flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/FindingService.java and web/FindingController.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: Auditor creates and edits allowed finding, reviewer sees latest version. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** The reviewer must never edit source evidence or use severity as the only finding identity.

### JR-110 — Reject Finding create/edit permissions hostile or failure flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/FindingService.java and web/FindingController.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: Nonmember edit and stale If-Match/version mutation rejected with 403/409. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** The reviewer must never edit source evidence or use severity as the only finding identity.

### JR-111 — Confirm Finding review transition prerequisites

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/FindingStatus.java and service/FindingReviewService.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/FindingStatus.java and service/FindingReviewService.java`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** The reviewer must never edit source evidence or use severity as the only finding identity.

### JR-112 — Specify Finding review transition contract

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/FindingStatus.java and service/FindingReviewService.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: Approve proposal for draft, in-review, finalized, withdrawn states and explicit legal transitions. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** The reviewer must never edit source evidence or use severity as the only finding identity.

### JR-113 — Implement Finding review transition slice

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/FindingStatus.java and service/FindingReviewService.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/FindingStatus.java and service/FindingReviewService.java` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** The reviewer must never edit source evidence or use severity as the only finding identity.

### JR-114 — Demonstrate Finding review transition valid flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/FindingStatus.java and service/FindingReviewService.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: Draft→Review→Finalized occurs by permitted actor with audit entry. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** The reviewer must never edit source evidence or use severity as the only finding identity.

### JR-115 — Reject Finding review transition hostile or failure flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/FindingStatus.java and service/FindingReviewService.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: Finalized unreviewed fields or illegal backwards jump rejected without mutation. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** The reviewer must never edit source evidence or use severity as the only finding identity.

### JR-116 — Confirm Deduplication across assets/engagements prerequisites

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/FindingDedupService.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/FindingDedupService.java`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** The reviewer must never edit source evidence or use severity as the only finding identity.

### JR-117 — Specify Deduplication across assets/engagements contract

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/FindingDedupService.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: Choose grouping policy by tenant, vulnerability and affected asset while retaining many-to-many evidence sources. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** The reviewer must never edit source evidence or use severity as the only finding identity.

### JR-118 — Implement Deduplication across assets/engagements slice

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/FindingDedupService.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/FindingDedupService.java` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** The reviewer must never edit source evidence or use severity as the only finding identity.

### JR-119 — Demonstrate Deduplication across assets/engagements valid flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/FindingDedupService.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: Two related observations link to one persistent finding under approved rules. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** The reviewer must never edit source evidence or use severity as the only finding identity.

### JR-120 — Reject Deduplication across assets/engagements hostile or failure flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/FindingDedupService.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: Different tenants or unrelated weaknesses are never silently merged. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** The reviewer must never edit source evidence or use severity as the only finding identity.

## Phase exit and rollback

Turn evidence into defensible finding records without conflating source and interpretation. Re-run affected prior phase tests; write an approved handoff with schema changes, failure cases and recovery path. Do not bypass a pending decision by guessing.
