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

## Verified regression and phase gate

All ten executable, test and fixture blobs introduced or changed by Session 16 matched the locally verified tree at `d45657b936f5b818d4d05d41865b2edf045dde44`. The pull request test merge `70f7d926485d3aea7b0b379823e5192fe9844334` had the same Git tree `1d336d8eb77b9790a5a910bb90bd415a93ef74d5` as the executable head.

| Check | Expected and observed |
|---|---|
| `mvn -B -ntp -f judgeit/backend/pom.xml verify` | Corretto 21.0.13.1, Maven 3.9.12, disposable PostgreSQL 16.9 on loopback, exit 0. 88 JUnit passed with zero failures, errors or skips. Each of the five new persistence cases applied V1/V2/V6/V7/V12/V13 and verified the repeat migration did nothing. |
| `sh scripts/test-session-01.sh` | Exit 0. 37 domain policy and 16 offline adapter assertions passed. |
| `sh scripts/test-session-02.sh` | Exit 0. 14 Python tests and three fixtures passed against two schemas. |
| `python3 scripts/test-session-04-fixtures.py` | Exit 0. Five fixture and OpenAPI tests passed. |
| `npm --prefix frontend test` and `npm --prefix frontend run build` | Node 24.22.3, Vitest 3.2.4, TypeScript/Vite, both exit 0. All 19 tests passed. |
| `sh scripts/test-session-09-browser.sh` | Headless Chrome for Testing 158.0.8127.88, exit 0. Original evidence stayed inert and the SLA panel agreed with the offline projection. |
| Python 3.12.14 `Draft202012Validator` with `FormatChecker` | Exit 0. Validated the schema and accepted `fixtures/session-16-sla.json` projection. Rejected extra rationale, an offset in place of Z, fractional seconds and policy version zero. |

The first Maven attempt had a Java runtime without the release-21 compiler. The next two hit a stale proxy endpoint and a missing proxy CA, then the database run hit a process-lifetime boundary. A complete JDK, per-invocation proxy settings, the system trust store and a same-invocation loopback fixture database gave the successful run above. The executor Chromium wrapper had no installed binary. The headless Chrome for Testing binary passed the same script.

JR-154 confirmed the new due instant, preserved policy and original due instant, and persisted actor, timestamp, reason and before/after values. JR-155 confirmed scope and actor denial, stable validation and revision conflicts, exactly one racing winner and database rejection of UPDATE, DELETE and TRUNCATE. JR-159 compared exact serialized output to the shared client and browser fixture. JR-160 established inclusive overdue status on the server clock, rejection of an unauthorized or nonrepresentable export, and preservation of audit history. The panel states the time of its last server observation. Continuous refresh and real authenticated delivery remain work for the approved application integration.

| JR | Status | Pushed checkpoint |
|---|---|---|
| JR-151 | DONE | [`9564894f`](https://github.com/Edison3060/JudgeIt/commit/9564894f98a50b18f5efc16f000deafdaf093006) |
| JR-152 | IN REVIEW | [`c1e4a8b4`](https://github.com/Edison3060/JudgeIt/commit/c1e4a8b40a2268b40b6cb44f72fe13702c073725) |
| JR-153 | IN REVIEW | [`ad19fa95`](https://github.com/Edison3060/JudgeIt/commit/ad19fa953b78c29a3e22f7aa3cb72c7935a11850) |
| JR-154 | IN REVIEW | [`bd3eae25`](https://github.com/Edison3060/JudgeIt/commit/bd3eae2527e64b629d8861bae9a9a172e3e37653) |
| JR-155 | IN REVIEW | [`b1332014`](https://github.com/Edison3060/JudgeIt/commit/b13320147ba65490b0e66bffbb0ec5516449aa44) |
| JR-156 | DONE | [`b79497b0`](https://github.com/Edison3060/JudgeIt/commit/b79497b0fd74f5e134517b159c9c819e142b8c60) |
| JR-157 | IN REVIEW | [`e64cf697`](https://github.com/Edison3060/JudgeIt/commit/e64cf69784fa6af6de585247b230cb59a279da39) |
| JR-158 | IN REVIEW | [`0132c3db`](https://github.com/Edison3060/JudgeIt/commit/0132c3db119d6dea3c75b6adeee3e8bb0f99ea7b) |
| JR-159 | IN REVIEW | [`fdf40e0c`](https://github.com/Edison3060/JudgeIt/commit/fdf40e0cbff860d6e26a28fc582aef20bc464114) |
| JR-160 | IN REVIEW | [`d45657b9`](https://github.com/Edison3060/JudgeIt/commit/d45657b936f5b818d4d05d41865b2edf045dde44) |

**READY WITH PROVISIONAL INTEGRATION.** Draft [PR #8](https://github.com/Edison3060/JudgeIt/pull/8) remains stacked on draft Phase 07. Phase 07 sign-off, live SLA policy and clocks, extension authority and reclassification, authenticated transport and CSRF, visibility and retention, production schema and security/release approval remain open. INT-001 is provisional and no authentic PLogIt or PatchIt handoff was exercised. Phase 09 report assembly can proceed independently from the Phase 08 branch ancestry after the controller is advanced.

[Pull request CI 45741171966](https://github.com/Edison3060/JudgeIt/actions/runs/45741171966) and [Push CI 45741163886](https://github.com/Edison3060/JudgeIt/actions/runs/45741163886) completed successfully, including Maven on isolated PostgreSQL, frontend, build and browser smoke.
