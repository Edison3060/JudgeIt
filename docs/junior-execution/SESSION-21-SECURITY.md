# Session 21 import and application authorization

Phase 11 stacks on draft Phase 10 PR #10, parent `763125d27cb3b6f17f2bede8ae5ae258dfa27727`. Phase 10 acceptance stays open. Migrations V1–V4 are used only where the existing disposable import fixtures require them. There are no new migrations. Builder Lead self-review applies to each checkpoint.

## JR-201

**DONE. Inventory the existing import boundary.**

Reviewed the JudgeIt Product Spec, suite handoff research and active source at Phase 10 head `763125d27cb3b6f17f2bede8ae5ae258dfa27727`. GitHub contents reads verified ImportController (plain Java adapter), SessionMutationGate (2 MiB generic upload), LegacyPLogItParser (2,000,000 bytes, depth 32, 200,000 tokens), ImportAuditService, ImportRepository and the V3–V4 disposable migrations. Declared import length already uses the parser cap. A lengthless stream currently uses the wider generic cap. The UI renders evidence as text via React interpolation. BootstrapSecurity permits GET health only. Owner/security review controls issuer/engagement authority, read deadlines, ingress quotas, privacy and any future archive support. Expected source inventory and missing prereqs, observed by direct branch reads. No runtime acceptance inferred from inventory.

## JR-202

**IN REVIEW. Specify the bounded legacy import contract.**

Use LegacyPLogItParser.MAX_BYTES (2,000,000 bytes) for both declared and streaming imports. Read at most cap plus one byte, return PAYLOAD_TOO_LARGE, and write no journal rows on rejection. Keep strict UTF-8, depth 32, token cap 200,000, bounded strings, attachment basenames and original UUIDs. Preserve Unicode names and Markdown as inert evidence text. Accept only the existing JSON upload representation, and keep archive extraction unsupported. Fixtures will exercise exact-cap padding, original UUIDs/digest, and an over-limit stream. The byte/depth/token bounds limit work per request. Wall-clock read deadlines, concurrent ingress, deployment latency and real producer privacy require owner/security acceptance. Reviewed FasterXML streaming constraints at https://github.com/FasterXML/jackson-core/blob/3.x/src/main/java/tools/jackson/core/StreamReadConstraints.java on 2026-11-28.

## JR-203

**IN REVIEW. Enforce the parser cap while reading uploads.**

ImportController now supplies the existing parser cap to SessionMutationGate's bounded read. The original gate entry point retains its JSON and upload ceilings. The overload clamps the caller-specified server limit to the generic ceiling. Declared oversize still rejects before reads, and lengthless uploads now stop after the parser cap plus one byte. The parser, immutable journal and frontend are unchanged by this slice. Roll back both Java edits together. The existing checks workflow now includes stacked Phase 11 and retains both remediation contract suites. CI compilation and runtime evidence follow in the validation checkpoints.

## JR-204

**IN REVIEW. Verify exact-cap ingestion and replay provenance.**

The exact-cap synthetic case pads the existing fixture to 2,000,000 bytes with inert JSON whitespace and submits without a declared length. Asserts one batch, the two original source UUIDs, independent SHA-256 of all uploaded bytes, and three authorized audit receipts across one initial ingestion and two replays (target ImportUploadTest, PostgreSQL disposable V1–V4). Local Java 21.0.13.1 compiled the real SessionMutationGate and SessionRegistry via `java com.sun.tools.javac.Main -source 21 -target 21 -d s21-smoke/classes s21-smoke/*.java`; the four-assertion smoke passed exact-cap acceptance, generic cap compatibility, read bounds and CSRF. Initial `--release 21` attempt exited 2 because the workspace runtime lacks release signatures. Database assertions are pending GitHub CI. Timing under deployment ingress and customer data is unverified.

## JR-205

**IN REVIEW. Verify a rejected upload stops reading before journal writes.**

Local Java gate smoke passed on inert over-limit bytes, with exactly 2,000,001 bytes consumed, PAYLOAD_TOO_LARGE returned and 31 bytes left unread. The PostgreSQL integration test adds the no-journal assertion against the actual adapter. Existing tests remain responsible for malformed/nested JSON, invalid names, inconsistent lengths and transactional rollback. No malicious artifacts or public endpoint used. Awaiting GitHub regression and deployment acceptance.

## JR-206

**DONE. Inventory current authorization and HTTP ownership.**

Verified on the active phase branch that BootstrapSecurity registers a health-only filter chain and HealthController is the only registered business HTTP surface found across the PR source inventory. ImportController, EvidenceController, ReportController and FinalizedRemediationExport are separately callable Java adapters/services. AccessPolicy and TenantGuard load active membership and scoped grants. SessionMutationGate handles CSRF and local quotas. Existing BootstrapHttpTest runs actual Spring HTTP and SessionMutationGateHttpTest runs a synthetic loopback harness. Production route bindings, ownership resolution, secure cookie lifecycle and shared limits require owner/security and infrastructure approval. Source inventory checked directly, no production route acceptance implied.

## JR-207

**IN REVIEW. Specify the scoped authorization and CSRF regression matrix.**

Test every current AccessPolicy action for auditor, lead auditor, viewer, client viewer and administrator against a saved membership. Resource checks include organization, client, engagement and final report state, with organization-only administration. The prototype HTTP mutation harness requires session-bound CSRF for POST, PUT, PATCH and DELETE and leaves the mutation counter untouched on denial. The isolated persistence case requires scoped upload and evidence read, denies cross-organization access and verifies row counts after missing CSRF and the ninth authenticated attempt. Spring's actual bootstrap remains health-only. Protected HTTP success statuses, production route enumeration, approved auth wiring, transport cookies and distributed rate limits remain review gates. Reviewed Spring Security CSRF guidance on 2026-11-28 at https://docs.spring.io/spring-security/reference/features/exploits/csrf.html.

## JR-208

**IN REVIEW. Add the persisted-scope role and action matrix.**

TenantGuardTest independently enumerates all five roles and all current AccessPolicy actions. Asserts allowed and denied scoped actions, cross-organization denial even with matching grant IDs, client and engagement boundaries, and draft report denial. Organization-level membership administration remains a distinct permission. Test-only change; roll back by reverting the new test method. GitHub CI will compile and execute the exact matrix.

## JR-209

**IN REVIEW. Exercise every supported mutation verb over loopback HTTP.**

The existing loopback server sends authenticated, CSRF-bound POST, PUT, PATCH and DELETE, expecting HTTP 204 for each and four handler calls. TenantGuardTest covers each role and the import tests exercise service receipts and persisted IDs. Production still exposes only health and has no scoped 200/201 application response to validate. Existing Spring bootstrap test checks actual health 200 and private 403. Final CI and actual deployment route checks are separate gates.

## JR-210

**IN REVIEW. Verify cross-scope and rejected mutation outcomes.**

Extended the actual Spring bootstrap evidence-path denial to GET, POST, PUT, PATCH and DELETE. The loopback test asserts each mutation receives 403/CSRF_INVALID without a handler call. The PostgreSQL test seeds an authorized import, checks the original UUID is readable within scope, denies a foreign-organization read, then checks missing token and the ninth attempt leave request bytes unread and expected journal row counts intact. Existing loopback rate test independently exercises 429. Live protected-route and deployment acceptance remain deferred; final CI pending.

## Verified session checkpoint

[Draft PR regression](https://github.com/Edison3060/JudgeIt/actions/runs/46153114033) passed on merge test ref `cfa656560dbc7ac36b718c60b50899157ff19f4b`. GitHub compare showed zero file differences from executable `7f1abdab3ae8239dea43f2500758ff0dce3b724d` and Phase 10 base `763125d27cb3b6f17f2bede8ae5ae258dfa27727` was the merge parent. JDK 21.0.13.1 and Maven 3.10.2 ran `mvn -B -ntp -f backend/pom.xml verify`. PostgreSQL 16.16 ran the disposable fixture schemas. All 118 JUnit tests passed with zero failures, errors or skips. ImportUploadTest passed 8, TenantGuardTest 4, SessionMutationGateHttpTest 3, and BootstrapHttpTest 6. `npm --prefix frontend test` passed 19 Vitest tests. The TypeScript/Vite build, headless Chrome evidence smoke, both remediation fixture suites (6 legacy and 3 native), prior JDK and Python policy, OpenAPI and fixture checks passed. The local dependency-free gate smoke passed four assertions after dropping the unavailable Java release signatures. Full Maven verification ran in GitHub Actions because local Maven and PostgreSQL were unavailable.

Scope guard and CSRF outcomes were exercised in the isolated adapters and test harness. Protected HTTP routes, approved session and tenant/issuer binding, ingestion deadlines and distributed throttling, independent security/privacy sign-off and authentic PLogIt/PatchIt verification remain open. No new schema or migration.

[Draft Phase 11 PR](https://github.com/Edison3060/JudgeIt/pull/11) stacks on unmerged Phase 10. READY WITH PROVISIONAL INTEGRATION supports the next bounded session.

- [JR-201](https://github.com/Edison3060/JudgeIt/commit/774bc10eef3048cbd404975dbd5482b943107ad0)
- [JR-202](https://github.com/Edison3060/JudgeIt/commit/0db7a029f3d09ce8e934ebff9b99b9e70be86671)
- [JR-203](https://github.com/Edison3060/JudgeIt/commit/e76304e98788b26452df49211e1d7a2e218156ac)
- [JR-204](https://github.com/Edison3060/JudgeIt/commit/c51393e3f04ae01b79c2cf2569340fe9f18545e9)
- [JR-205](https://github.com/Edison3060/JudgeIt/commit/f5712b5b7f42f45c5ffec7296aa40d9692640959)
- [JR-206](https://github.com/Edison3060/JudgeIt/commit/88e3bfa35d57e288887208ef8fb24c19277f8946)
- [JR-207](https://github.com/Edison3060/JudgeIt/commit/c7c3a7684dee7521d51f59ecc275a38ee85309ca)
- [JR-208](https://github.com/Edison3060/JudgeIt/commit/ab1ac7a5761e643c86c19f5a898eeb1617863667)
- [JR-209](https://github.com/Edison3060/JudgeIt/commit/db49881e369b939c5b05c3b3ea3b57fb7a37dfc4)
- [JR-210](https://github.com/Edison3060/JudgeIt/commit/7f1abdab3ae8239dea43f2500758ff0dce3b724d)
