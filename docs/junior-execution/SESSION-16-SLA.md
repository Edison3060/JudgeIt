# Session 16 SLA exception and deadline presentation evidence

## JR-151 prerequisites

Reviewed Phase 08 head `443c35800e47bf0ef446ebe13b5eee47a698ad76`, draft PR #8, the Phase 08 roadmap, app and suite specs and DEC-2026-29/30. Repository path reads for production `domain/SlaOverride.java` and `web/SlaController.java` returned 404. Session 15's `SlaService` computes a value in test sources and V12 stores policy versions in a disposable schema. V7 ties review audit to the exact authoring scope, V11 audits priority, and `TenantGuard` resolves current membership. The bootstrap HTTP filter permits public health only. There is no persisted SLA deadline or exception history in that baseline.

Product ownership covers the designated approver, reclassification, extension bounds, rationale visibility and calendar. Security and privacy review owns transport, authorization, audit access and retention. Phase 07 sign-off is outstanding. Recommended approach is an append-only, revision-checked extension in a disposable schema, preserving the original due instant and authorizing via the existing scoped finalizer permission. Reclassification remains pending product policy. Builder Lead reviewed the inventory. No runtime test was needed for this source inventory.

## JR-152

Disposable V13 stores an immutable assignment linked to the exact finalized finding and V12 policy key, and an append-only change for each accepted extension. Each change carries actor ID, UTC recorded instant, required bounded rationale, prior due instant and new due instant. Only a lead with the same client and engagement grants may read rationale or request extensions. The trusted authoring issuer is part of every lookup. The provisional action extends an already assigned deadline strictly forward and takes an expected current revision. Reclassification, deadline reduction and live role/policy approval remain open.

Acceptance fixture: a November 2 13:00 UTC original deadline at revision 0 extends to November 4 13:00 UTC. Revision 1 retains the original instant and records before/after plus the server-resolved lead. Ordinary auditor, another issuer, blank reason, earlier deadline and stale revision fail with stable outcomes. Competing writes at the same revision can produce only one audit record. No HTTP or production schema is authorized.

## JR-153

V13 adds test-only `ci_sla_assignments` and `ci_sla_extensions`. The scoped repository pins the policy/zone and finds the latest audited extension in the same read. The primary key rejects simultaneous writes for one revision. Update, delete and truncate triggers preserve assignment and extensions. Only the authorized service constructs accepted audit events. Rollback is dropping the disposable schema. No runtime controller or migration wiring was added. Build and live disposable-schema evidence are tracked with JR-154/155.

## JR-154

The disposable PostgreSQL case `leadExtensionPreservesPolicyAndOriginalDeadlineAndRecordsAnAuditEvent` uses an exact policy version and a computed November 2 deadline. Its assertions cover actor, trimmed rationale, before/after, recorded instant and new lookup. Verification is pending at this checkpoint after the base executor Java had no matching compiler. See the session regression for the executed result. No HTTP route applies to the isolated slice.

## JR-155

The negative fixture asserts ACCESS_DENIED for ordinary auditors and another engagement, SLA_ASSIGNMENT_NOT_FOUND for another issuer, INVALID_SLA_EXTENSION for blank reason and a reduced due instant, and SLA_REVISION_CONFLICT for replay. Two same-revision extension requests must leave exactly one record. An actual database update, delete and truncate must fail and leave the row and immutable original intact. Local execution will be reconciled with the regression.

## JR-156

At Phase 08 baseline `443c3580`, `frontend/src/components/SlaPanel.tsx` returned 404. `App.tsx` contains the bootstrap routes and `EvidenceDetail.tsx` models evidence, with no finding SLA UI. `OfflineAppHandoff.stagePatchItExport` checks transfer policy and copies supplied bytes; it has no typed remediation serializer. The production API remains health-only. The PatchIt Phase 08 branch already contains an internal imported SLA view and a provisional strict [intake schema](https://github.com/Edison3060/PatchIt/blob/work/patchit-phase-08/contracts/patchit-judgeit-sla-v1.schema.json) (blob `5c53990084e11fbb71e414e369746a98e1f6db86`). It requires a whole-second UTC `dueAt` and `sourceEventAt` when set and an opaque `policyVersion`. It has no timezone or rationale fields and currently restricts full tasks to CVSS 3.1. Its own documented producer approval is still open. Product ownership covers approved JudgeIt presentation and PatchIt serialization. Security and privacy review owns rationale access and retention. No tests were needed for this source inventory.

## JR-157

Both views derive current due time and IANA zone from a fresh exact-scope persisted assignment. The lead-only detail includes immutable original dueAt, policy version, latest rationale, and an ON_TRACK or OVERDUE status checked on a server clock. Due at or before the check instant is OVERDUE. Show the check instant and UTC deadline directly. A stale lower revision or older same-revision check cannot replace a fresher response for the same finding. A missing snapshot reports unavailable.

The synthetic offline projection is `judgeit-sla-projection/0` with sourceFindingId, policyVersion, sourceEventAt, dueAt and timezone. It uses the export permission, accepts no client snapshot, excludes rationale and actor, and rejects precision loss for PatchIt's candidate whole-second fields. It is a replaceable one-way staging shape, with no claim of consumer compatibility. Reconcile timezone and CVSS v4.0 in Phase 10; do not add keys to PatchIt's strict provisional envelope.

## JR-158

The unregistered SlaPresentation adapter reads through the lead and export guards and serializes only the versioned target fields. The local JSON Schema declares required fields and whole-second UTC encoding. SlaPanel renders scoped status, current/original values, IANA zone, and inert rationale. A lower revision or older same-revision observation preserves the latest accepted state. The component is isolated from app routes. Rollback removes the test adapter and unused panel without schema changes. Executed checks are reconciled below.

## JR-159

The Java disposable-schema test compares serialized detail and projection against the same fixture consumed by the frontend and real-browser smoke. The expected current deadline is 2026-11-04T13:00:00Z, original 2026-11-02T13:00:00Z, zone America/New_York and version 1. Exact JSON comparison also protects the allowlisted field set. The browser script asserts the UTC datetime attribute and visible zone alongside the previous inert-evidence regression. Verification outcome is reconciled in this session's regression.

## JR-160

With a fake local clock set to 2000 and a fresh overdue response, the panel continued to show Overdue after same-revision older and lower-revision later responses. Missing, malformed revision and wrong-finding data produced a safe unavailable view. Rationale remained inert text. The full Vitest suite passed 19 tests including three for this panel. TypeScript/Vite production build passed. Local JSON Schema validation accepted the target fixture and rejected extra rationale, non-Z time, fractional time and policy version zero. JDBC test cases assert inclusive overdue on the trusted server clock, export authorization, current-snapshot agreement, omission of private fields, and rejection of unsupported precision without mutating history. The full backend/browser evidence is reconciled below.
