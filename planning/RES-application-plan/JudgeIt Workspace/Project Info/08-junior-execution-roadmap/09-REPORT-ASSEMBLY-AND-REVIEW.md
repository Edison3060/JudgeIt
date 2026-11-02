# Phase 09 — Report assembly and review

**Prerequisite:** Phase 08 signed off. **Exit gate:** Publish a client-facing auditor report distinct from PLogIt's raw evidence PDF.

**Important:** JudgeIt currently has planning docs and limited Compose/Caddy scaffolding, **no backend/frontend application source**. All below are future work. Paths labeled proposed do not exist yet; settle product/contract decisions before implementing them.

### JR-161 — Confirm Report scope and structure prerequisites

- **Where:** `JudgeIt - Product Spec.md and proposed backend/src/main/java/io/muzoo/ssc/judgeit/report/ReportTemplate.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `JudgeIt - Product Spec.md and proposed backend/src/main/java/io/muzoo/ssc/judgeit/report/ReportTemplate.java`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** No hidden source note or unapproved finding may appear in finalized client report.

### JR-162 — Specify Report scope and structure contract

- **Where:** `JudgeIt - Product Spec.md and proposed backend/src/main/java/io/muzoo/ssc/judgeit/report/ReportTemplate.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: Approve sections, branded identity, methodology, executive summary, scope, limitations and findings table. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** No hidden source note or unapproved finding may appear in finalized client report.

### JR-163 — Implement Report scope and structure slice

- **Where:** `JudgeIt - Product Spec.md and proposed backend/src/main/java/io/muzoo/ssc/judgeit/report/ReportTemplate.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `JudgeIt - Product Spec.md and proposed backend/src/main/java/io/muzoo/ssc/judgeit/report/ReportTemplate.java` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** No hidden source note or unapproved finding may appear in finalized client report.

### JR-164 — Demonstrate Report scope and structure valid flow

- **Where:** `JudgeIt - Product Spec.md and proposed backend/src/main/java/io/muzoo/ssc/judgeit/report/ReportTemplate.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: Approved outline maps each exported section to report owner and evidence source. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** No hidden source note or unapproved finding may appear in finalized client report.

### JR-165 — Reject Report scope and structure hostile or failure flow

- **Where:** `JudgeIt - Product Spec.md and proposed backend/src/main/java/io/muzoo/ssc/judgeit/report/ReportTemplate.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: Draft/withdrawn findings excluded from final report unless explicitly allowed. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** No hidden source note or unapproved finding may appear in finalized client report.

### JR-166 — Confirm Safe rendered finding content prerequisites

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/report/ReportRenderService.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `proposed backend/src/main/java/io/muzoo/ssc/judgeit/report/ReportRenderService.java`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** No hidden source note or unapproved finding may appear in finalized client report.

### JR-167 — Specify Safe rendered finding content contract

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/report/ReportRenderService.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: Escape Markdown/HTML, bound images and tables, preserve original source provenance and redaction policy. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** No hidden source note or unapproved finding may appear in finalized client report.

### JR-168 — Implement Safe rendered finding content slice

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/report/ReportRenderService.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `proposed backend/src/main/java/io/muzoo/ssc/judgeit/report/ReportRenderService.java` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** No hidden source note or unapproved finding may appear in finalized client report.

### JR-169 — Demonstrate Safe rendered finding content valid flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/report/ReportRenderService.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: Synthetic final finding renders in PDF/HTML with expected title, severity and references. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** No hidden source note or unapproved finding may appear in finalized client report.

### JR-170 — Reject Safe rendered finding content hostile or failure flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/report/ReportRenderService.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: Malicious HTML, long strings and missing attachment bytes display safely. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** No hidden source note or unapproved finding may appear in finalized client report.

### JR-171 — Confirm Report reviewer approval prerequisites

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/ReportApprovalService.java and frontend/src/pages/Reports.tsx` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/ReportApprovalService.java and frontend/src/pages/Reports.tsx`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** No hidden source note or unapproved finding may appear in finalized client report.

### JR-172 — Specify Report reviewer approval contract

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/ReportApprovalService.java and frontend/src/pages/Reports.tsx` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: Finalize only authorized report revision with reviewer and immutable generation audit. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** No hidden source note or unapproved finding may appear in finalized client report.

### JR-173 — Implement Report reviewer approval slice

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/ReportApprovalService.java and frontend/src/pages/Reports.tsx` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/ReportApprovalService.java and frontend/src/pages/Reports.tsx` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** No hidden source note or unapproved finding may appear in finalized client report.

### JR-174 — Demonstrate Report reviewer approval valid flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/ReportApprovalService.java and frontend/src/pages/Reports.tsx` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: Lead previews, approves and downloads same report revision. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** No hidden source note or unapproved finding may appear in finalized client report.

### JR-175 — Reject Report reviewer approval hostile or failure flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/service/ReportApprovalService.java and frontend/src/pages/Reports.tsx` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: Unapproved report, stale revision or member download denied. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** No hidden source note or unapproved finding may appear in finalized client report.

### JR-176 — Confirm Report export integrity prerequisites

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/web/ReportController.java and tests` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `proposed backend/src/main/java/io/muzoo/ssc/judgeit/web/ReportController.java and tests`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** No hidden source note or unapproved finding may appear in finalized client report.

### JR-177 — Specify Report export integrity contract

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/web/ReportController.java and tests` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: Stream bounded PDF with safe filename, correct content-type, tenant-scoped access and traceable generatedAt. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** No hidden source note or unapproved finding may appear in finalized client report.

### JR-178 — Implement Report export integrity slice

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/web/ReportController.java and tests` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `proposed backend/src/main/java/io/muzoo/ssc/judgeit/web/ReportController.java and tests` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** No hidden source note or unapproved finding may appear in finalized client report.

### JR-179 — Demonstrate Report export integrity valid flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/web/ReportController.java and tests` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: Download report and verify checksum, pagination and engagement scope. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** No hidden source note or unapproved finding may appear in finalized client report.

### JR-180 — Reject Report export integrity hostile or failure flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/web/ReportController.java and tests` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: Report for foreign tenant or oversized payload never leaks evidence. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** No hidden source note or unapproved finding may appear in finalized client report.

## Phase exit and rollback

Publish a client-facing auditor report distinct from PLogIt's raw evidence PDF. Re-run affected prior phase tests; write an approved handoff with schema changes, failure cases and recovery path. Do not bypass a pending decision by guessing.
