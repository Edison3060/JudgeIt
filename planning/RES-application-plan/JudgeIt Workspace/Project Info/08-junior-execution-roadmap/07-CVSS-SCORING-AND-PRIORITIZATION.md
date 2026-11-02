# Phase 07 — CVSS scoring and prioritization

**Prerequisite:** Phase 06 signed off. **Exit gate:** Preserve standard-specific fields and separate technical severity, risk priority and SLA.

**Important:** JudgeIt currently has planning docs and limited Compose/Caddy scaffolding, **no backend/frontend application source**. All below are future work. Paths labeled proposed do not exist yet; settle product/contract decisions before implementing them.

### JR-121 — Confirm CVSS v4.0 schema and validation prerequisites

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/CvssAssessment.java and scoring/CvssValidator.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/CvssAssessment.java and scoring/CvssValidator.java`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not invent a CVSS score, treat EPSS as impact or conflate OWASP reference with a formal finding.

### JR-122 — Specify CVSS v4.0 schema and validation contract

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/CvssAssessment.java and scoring/CvssValidator.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: Store standard version, full vector, Base/Threat/Environmental metrics and score provenance; retain legacy 3.1 where approved. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not invent a CVSS score, treat EPSS as impact or conflate OWASP reference with a formal finding.

### JR-123 — Implement CVSS v4.0 schema and validation slice

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/CvssAssessment.java and scoring/CvssValidator.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/CvssAssessment.java and scoring/CvssValidator.java` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not invent a CVSS score, treat EPSS as impact or conflate OWASP reference with a formal finding.

### JR-124 — Demonstrate CVSS v4.0 schema and validation valid flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/CvssAssessment.java and scoring/CvssValidator.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: Known FIRST vector fixture parses and returns expected score/labels. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not invent a CVSS score, treat EPSS as impact or conflate OWASP reference with a formal finding.

### JR-125 — Reject CVSS v4.0 schema and validation hostile or failure flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/CvssAssessment.java and scoring/CvssValidator.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: Wrong version/vector mix, unsupported metric and nonfinite score rejected. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not invent a CVSS score, treat EPSS as impact or conflate OWASP reference with a formal finding.

### JR-126 — Confirm CVSS calculator integration prerequisites

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/scoring/CvssCalculator.java and frontend/src/components/CvssEditor.tsx` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `proposed backend/src/main/java/io/muzoo/ssc/judgeit/scoring/CvssCalculator.java and frontend/src/components/CvssEditor.tsx`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not invent a CVSS score, treat EPSS as impact or conflate OWASP reference with a formal finding.

### JR-127 — Specify CVSS calculator integration contract

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/scoring/CvssCalculator.java and frontend/src/components/CvssEditor.tsx` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: Use validated official equation/library or audited calculator; never freehand approximate scoring. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not invent a CVSS score, treat EPSS as impact or conflate OWASP reference with a formal finding.

### JR-128 — Implement CVSS calculator integration slice

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/scoring/CvssCalculator.java and frontend/src/components/CvssEditor.tsx` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `proposed backend/src/main/java/io/muzoo/ssc/judgeit/scoring/CvssCalculator.java and frontend/src/components/CvssEditor.tsx` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not invent a CVSS score, treat EPSS as impact or conflate OWASP reference with a formal finding.

### JR-129 — Demonstrate CVSS calculator integration valid flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/scoring/CvssCalculator.java and frontend/src/components/CvssEditor.tsx` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: Published test vectors and edge cases match FIRST expected values. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not invent a CVSS score, treat EPSS as impact or conflate OWASP reference with a formal finding.

### JR-130 — Reject CVSS calculator integration hostile or failure flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/scoring/CvssCalculator.java and frontend/src/components/CvssEditor.tsx` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: Invalid metric edit does not persist altered finalized assessment. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not invent a CVSS score, treat EPSS as impact or conflate OWASP reference with a formal finding.

### JR-131 — Confirm CVE/CWE/OWASP references prerequisites

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/FindingReference.java and web DTOs` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/FindingReference.java and web DTOs`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not invent a CVSS score, treat EPSS as impact or conflate OWASP reference with a formal finding.

### JR-132 — Specify CVE/CWE/OWASP references contract

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/FindingReference.java and web DTOs` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: Store type, identifier, link, source and verification date as references, not automatically confirmed exploit claims. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not invent a CVSS score, treat EPSS as impact or conflate OWASP reference with a formal finding.

### JR-133 — Implement CVE/CWE/OWASP references slice

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/FindingReference.java and web DTOs` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/FindingReference.java and web DTOs` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not invent a CVSS score, treat EPSS as impact or conflate OWASP reference with a formal finding.

### JR-134 — Demonstrate CVE/CWE/OWASP references valid flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/FindingReference.java and web DTOs` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: Valid CVE/CWE and OWASP category reference is saved and displayed with provenance. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not invent a CVSS score, treat EPSS as impact or conflate OWASP reference with a formal finding.

### JR-135 — Reject CVE/CWE/OWASP references hostile or failure flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain/FindingReference.java and web DTOs` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: Malformed ID or untrusted javascript: URL rejected. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not invent a CVSS score, treat EPSS as impact or conflate OWASP reference with a formal finding.

### JR-136 — Confirm Risk priority and override audit prerequisites

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/PriorityService.java and frontend/src/pages/FindingDetail.tsx` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/PriorityService.java and frontend/src/pages/FindingDetail.tsx`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not invent a CVSS score, treat EPSS as impact or conflate OWASP reference with a formal finding.

### JR-137 — Specify Risk priority and override audit contract

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/PriorityService.java and frontend/src/pages/FindingDetail.tsx` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: Business priority is distinct from CVSS severity and uses explained, reviewable overrides. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not invent a CVSS score, treat EPSS as impact or conflate OWASP reference with a formal finding.

### JR-138 — Implement Risk priority and override audit slice

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/PriorityService.java and frontend/src/pages/FindingDetail.tsx` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/PriorityService.java and frontend/src/pages/FindingDetail.tsx` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not invent a CVSS score, treat EPSS as impact or conflate OWASP reference with a formal finding.

### JR-139 — Demonstrate Risk priority and override audit valid flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/PriorityService.java and frontend/src/pages/FindingDetail.tsx` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: Authorized lead overrides priority with recorded reason, original score unchanged. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not invent a CVSS score, treat EPSS as impact or conflate OWASP reference with a formal finding.

### JR-140 — Reject Risk priority and override audit hostile or failure flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/PriorityService.java and frontend/src/pages/FindingDetail.tsx` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: Unprivileged override and missing rationale rejected and audited. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not invent a CVSS score, treat EPSS as impact or conflate OWASP reference with a formal finding.

## Phase exit and rollback

Preserve standard-specific fields and separate technical severity, risk priority and SLA. Re-run affected prior phase tests; write an approved handoff with schema changes, failure cases and recovery path. Do not bypass a pending decision by guessing.
