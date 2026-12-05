# JudgeIt Session 18 report approval and PDF evidence

Phase 09 continues on draft PR #9, stacked on unmerged Phase 08. Source assessed from Phase 09 baseline `5f44aa751596af504f2bb69855a3fdfe6d33454c`. Fixtures and services are isolated; report policy and delivery remain provisional.

## JR-171

Reviewed the Product Spec §4.4, Session 17 preview classes and tests, existing TenantGuard and AccessPolicy, frontend route inventory, and draft PR #9 against its Phase 08 base. Found a scoped HTML preview and existing API-deny-by-default baseline, with no Reports page, approval record, trusted snapshot loader, approval route or report persistence. The project owner owns reviewer entitlement and report content, the privacy owner owns disclosure and retention, and security owns scoped authentication and CSRF. Phase 08 sign-off remains open. GitHub confirmed prior executable push 45836272199 and draft PR regression 45836287735 both succeeded. This inventory exercises no new API or migration.

## JR-172

Provisional typed contract: a trusted server supplies an exact scoped report UUID, expected current revision and authoritative report candidates. A scoped Lead Auditor saves and previews a validated snapshot, then approves the exact pending revision. Approval captures the authenticated reviewer UUID, server UTC time and the immutable snapshot. A duplicate approval returns the original receipt; a concurrent draft edit or approval with a stale revision fails. An approved report cannot be replaced under the same ID. The acceptance fixtures will cover an exact successful revision, stale draft, cross-scope, non-lead, missing session and concurrent actions. Keep records in bounded isolated memory until the owner approves production persistence, disclosure, retention and report entitlements.

## JR-173

Implemented the in-memory exact-revision service and refactored the existing HTML renderer to accept the same internal snapshot. Scope keys contain organization, client, engagement and issuer. Session identity comes from TenantGuard, which rechecks current membership, and the service captures the server clock. A synchronized transition binds immutable approval to the exact snapshot and refuses draft replacement after approval. Maven compilation of 48 main and 33 test sources passed with Temurin 21.0.9 and Maven 3.9.11. Initial build attempts hit a Maven proxy/DNS issue, a JRE without javac, then Surefire artifact resolution after compilation. Those harness failures grant no test result. No route or database table was introduced. Rollback is removal of these unregistered classes and the renderer refactor; there is no data migration.

## JR-174

On the Maven-compiled classes (Temurin 21.0.9), `java -jar tooling/junit-console.jar execute --class-path backend/target/classes:backend/target/test-classes --select-class io.muzoo.ssc.judgeit.report.ReportPreviewTest --select-class io.muzoo.ssc.judgeit.report.ReportApprovalTest` ran eight tests, all passed and none skipped. The fixed-clock fixture confirmed saved and reopened HTML were identical, reviewer UUID and timestamp came from server authorities, a retry returned the same receipt, and the preview displayed approved copy while omitting private notes and the source UUID. The source fixture kept its exact UUID. Same-revision PDF retrieval follows in JR-178/179. Local Maven Surefire remained blocked by artifact resolution at this checkpoint.

## JR-175

Maven test-compile and JUnit Platform Console on Temurin 21.0.9 passed 10 report tests with no failures or skips. The synthetic tests observed STALE_REPORT_REVISION on a replaced revision, ACCESS_DENIED for another organization and a downgraded Auditor role, REPORT_NOT_FOUND under a different issuer, and UNAUTHENTICATED without a session. Concurrent draft edit and approval allowed one transition and rejected the loser; replay preserved the existing approval. Unapproved and non-lead PDF retrieval are exercised in JR-180. No HTTP or production retention evidence.

## JR-176

Verified the Phase 09 backend report package and test inventory, bootstrap health-only routing, existing EvidenceController adapter pattern, Product Spec §4.4 and official Phase 09 exit criteria. Existing code supplies scoped preview and immutable in-process approval but had no PDF renderer, dependency, download adapter, approval-backed delivery or retention layer. The project owner owns presentation and report disposition, the privacy owner owns external disclosure/retention, and security owns authorization, storage and delivery. Before product delivery, require a trusted scoped snapshot, approved content and role policy, durable generation audit, authenticated routes with CSRF on mutations, accessibility and actual publish/release evidence.

## JR-177

Contract for the isolated export: generate an inert text PDF from the exact approved snapshot, cap at 20 pages and 128 KiB, and bind SHA-256, byte length and UTC generatedAt to the immutable approval. Authorize the scoped Lead Auditor before lookup; refuse missing, unapproved and stale reports. Use a fixed ASCII filename stem plus numeric revision, application/pdf, no-store and nosniff, and RFC 9530 Content-Digest for the streamed bytes. Initial PDF text is limited to the built-in Courier font repertoire. Reject unsupported characters rather than changing report content. Fixtures will parse pages/text and verify digest, safe metadata, missing or denied access, oversized reports and the state after a failed export. Consulted [PDFBox downloads](https://pdfbox.apache.org/download.html), [PDFBox security](https://pdfbox.apache.org/security.html) and [RFC 9530](https://www.rfc-editor.org/rfc/rfc9530.html) on 2026-11-27. Selected Apache PDFBox 3.0.8 for its supported generation APIs. No PDF parsing, links, attachments or remote resources enter the runtime rendering path.

## JR-178

Implemented a bounded PDFBox 3.0.8 renderer and unregistered download controller. Approval commits one byte artifact, reviewer/revision/UTC time and checksum only after generation succeeds; retries reuse the same artifact. The renderer uses fixed text drawing and numbered pages, and the controller emits application/pdf, attachment filename, byte length, SHA-256 Content-Digest, generated time and no-store/nosniff. Maven `-Dtest=ReportPreviewTest,ReportApprovalTest test` passed all 10 existing and approval tests after loading the workspace runtime's trusted CA and fresh proxy settings. No production route, font policy, durable storage or browser report page. Remove the isolated renderer/controller and PDFBox dependency to roll back without data changes.

## JR-179

Maven `-Dtest=ReportPreviewTest,ReportApprovalTest test` passed 11 tests with no failures or skips using Temurin 21.0.9 and Maven 3.9.11. The scoped lead fixture previewed and approved the saved revision, then downloaded its PDF twice. The byte arrays matched and the independently computed SHA-256 and byte length matched the response metadata. PDFBox parsed multiple numbered pages, the UTC creation time, intended French accent, severity and reference identifier. No private note, original source UUID, source URL, annotation, embedded content or document open action was present. The controller is unregistered and no HTTP endpoint was exercised.

## JR-180

The isolated tests returned REPORT_NOT_APPROVED for draft retrieval, STALE_REPORT_REVISION for a superseded revision, ACCESS_DENIED for a foreign organization/engagement and Auditor or Client Viewer roles, and UNAUTHENTICATED without a session. A 50-finding fixture exceeded the page bound, and Thai text exceeded the provisional Courier repertoire. Both generation failures preserved the draft and made no bytes available. A revised supported draft approved and downloaded; an OutputStream could not alter stored bytes. The first 14-test focused pass exposed a PDFBox warning on the rejected-text path. The renderer now closes the text block in finally, and the PostgreSQL-backed Maven regression reran 102 JUnit tests including all 14 report tests, zero failures/errors/skips, with no repeat of that warning. Actual wired HTTP, accessibility, durable approval/storage and release review remain pending.

## Reviewed phase verification

[Push CI 45927232667](https://github.com/Edison3060/JudgeIt/actions/runs/45927232667) and [draft PR CI 45927237105](https://github.com/Edison3060/JudgeIt/actions/runs/45927237105) passed on executable `9872f27f5cf8a9f39a76e4bb08df33e258e96610`. PR #9's merge candidate `4e01736dafc00ecb998b418f29971617a6f92b06` had the same Git tree `d8c4054cee7d1ccf79935357ca8cad54bd05635e` and Phase 08 parent `bb18b27792024c3c344b7539fe60e21eec1acf93`.

Local `mvn -B -ntp -f backend/pom.xml verify` passed 102 JUnit tests, with zero failures, errors or skips, including seven report approval/PDF and seven existing preview tests. It used Temurin 21.0.9, Maven 3.9.11, PostgreSQL 16.9, the existing disposable-schema test flags and CI marker, a workspace temp directory, the trusted runtime CA and an explicit Mockito test agent. Initial harness attempts encountered local proxy/DNS and trust errors, a JRE missing javac, Surefire resolution, and a PostgreSQL Unix socket restriction; successful execution used a fresh HTTPS proxy/trust configuration and loopback-only PostgreSQL with Unix sockets disabled. The first version of the unsupported-text test triggered a PDFBox unclosed-text warning; JR-180 fixed that and reran the full suite.

`npm --prefix frontend test` passed 19 Vitest tests and `npm --prefix frontend run build` passed TypeScript and Vite. `sh scripts/test-session-01.sh` passed 37 domain and 16 offline policy assertions. `sh scripts/test-session-02.sh` passed 14 Python tests and three fixture validations against two schemas. `python3 scripts/test-session-04-fixtures.py` passed five tests. `sh scripts/test-session-09-browser.sh` passed the existing evidence/SLA smoke on Chrome for Testing 149.0.7827.0. The initial browser binary on PATH lacked its executable and was replaced in the local harness; the Vite startup retry succeeded.

An independent Poppler smoke test on a synthetic service export (`pdfinfo`, `pdftotext`, and Python `hashlib`) decoded a 1,422-byte, two-page PDF, extracted both page footers, and matched the adapter's SHA-256 Content-Digest. The observed digest was `cf813713aa745ed1d710d6135e8a87401c69995fca4f39888a0de3106b6777fe`. The document reported no JavaScript or encryption. This was an isolated compatibility test on synthetic data.

## Pushed JR checkpoints

- JR-171 [`ab60bbe3`](https://github.com/Edison3060/JudgeIt/commit/ab60bbe343ba67999b9278fd579971da4670b50d)
- JR-172 [`859a792c`](https://github.com/Edison3060/JudgeIt/commit/859a792c2d7af7581853637122519be088175f7d)
- JR-173 [`f9a84473`](https://github.com/Edison3060/JudgeIt/commit/f9a84473031a6c87897b97a77037db0549e0485c)
- JR-174 [`78882ca8`](https://github.com/Edison3060/JudgeIt/commit/78882ca85b92fdca89d98878e0f3c79677926067)
- JR-175 [`398b8cf8`](https://github.com/Edison3060/JudgeIt/commit/398b8cf86ca0f3e919d29c1070898b9bd6f2d44c)
- JR-176 [`08c2c46f`](https://github.com/Edison3060/JudgeIt/commit/08c2c46f8b07e27e4290bc78747bbb1f2a409956)
- JR-177 [`3b6add08`](https://github.com/Edison3060/JudgeIt/commit/3b6add085034b51fd074ac3d53ef50fe271becf0)
- JR-178 [`50067cb1`](https://github.com/Edison3060/JudgeIt/commit/50067cb179ca73c2008b732ac942368ad2fde8f1)
- JR-179 [`cda3aed5`](https://github.com/Edison3060/JudgeIt/commit/cda3aed57e301054bd52b0dbd47207c552f458ea)
- JR-180 [`9872f27f`](https://github.com/Edison3060/JudgeIt/commit/9872f27f5cf8a9f39a76e4bb08df33e258e96610)

## Phase acceptance and handoff

PR #9 remains draft and unmerged, stacked on unmerged Phase 08 PR #8. Phase 08 sign-off, human phase review, approved branding/disclosure and client roles, trusted snapshot wiring, durable report/audit storage and retention, production Unicode and accessibility, authenticated HTTP/CSRF, authentic cross-app evidence and security/release review are open. The prototype keeps up to 32 records in process and accepts scoped Leads at the unregistered adapter. INT-001 stays PROVISIONAL.

READY WITH PROVISIONAL INTEGRATION. The next eligible increment is Session 19, JR-181–JR-190, on `work/judgeit-phase-10` to stack on unmerged Phase 09. The controller is saved independently after verifying this handoff. No Session 19 implementation was started.
