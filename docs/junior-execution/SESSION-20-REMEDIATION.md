# Session 20 remediation export evidence

Scope is JR-191–JR-200 on the existing Phase 10 branch, stacked on Phase 09 in [draft PR #10](https://github.com/Edison3060/JudgeIt/pull/10). Production starts at V1 and V2–V13 remain disposable test migrations. INT-001 and INT-002 are provisional.

## JR-191

Inventory scoring priority and deadline prerequisites. **DONE**. Reviewed Phase 10 baseline `657b58a4491042ee996061e24a13df935add9af1`, product and suite specs, CvssAssessment, CvssValidator, FindingPriority, test-only SlaPresentation, and the current /0 schema and adapter. Git Trees showed the proposed RemediationTaskExport DTO is absent. Existing CVSS is 4.0 and uses explicit nomenclature, local priority is independently reasoned, and deadline projection carries exact UTC instants and a policy zone. PatchIt TaskParser and SLA schema at `1365a942174fb221b769eac1f4b9b83f881b7153` require 3.1 and enforce an exact field set. Wire compatibility, authoritative deadline/snapshot wiring, priority rationale disclosure, and trusted tenant/issuer and asset bindings require JudgeIt and PatchIt owner decisions. No executable or migration change in this source-only inventory.

## JR-192

Specify native CVSS and SLA export contract. **IN REVIEW**. Added the provisional judgeit-remediation/1 schema and synthetic valid/missing-score JSON fixtures. Draft 2020-12 validation with Python jsonschema 4.26.0 accepted the valid file and rejected the missing base score. The native boundary preserves CVSS 4.0 version, validated vector, nomenclature, both scores, derived severity and independent priority; carries explicitly prepared disclosure copy and exact UTC deadline and source-event instants, policy version and named zone. The synthetic /0 adapter remains separate. Owner approval of the version, disclosure, authority bindings and PatchIt native compatibility remains open.

## JR-193

Project typed CVSS priority and deadline metadata. **IN REVIEW**. Added RemediationTaskExport and typed inputs. Projection uses the existing CVSS validator and severity derivation, retains fixed decimal scale and exact timing, validates a named policy zone, and requires bounded explicitly curated text. JDK runtime 21.0.13.1 with ECJ 3.42.0 (`java -jar ecj.jar -21 -proc:none`) compiled the DTO and its owning dependencies, exit 0. Previous Session 19 Python suite passed 6/6. Local Maven test compilation failed resolving the Spring Boot 4.1.2 parent due to restricted DNS. Rolling back the isolated change requires reverting the DTO; no database or HTTP changes. Trusted upstream records and signed compatibility remain open.

## JR-194

Verify native remediation metadata round trip. **IN REVIEW**. JUnit Console 1.13.4 selected RemediationTaskExportTest, 1/1 passed on Java 21.0.13.1 with Jackson 3.0.4. JSON round-trip retained UUIDs, asset reference, CVSS 4.0 and score 9.3, CRITICAL severity, HIGH priority and deadline 2026-12-01T12:00:00.123456789Z. Python `python3 scripts/test-session-20-remediation.py` passed 2/2 with the independently authored native sample and confirmed the legacy preview refuses the new version. Added the script to the existing Phase 10 CI branch filters. The round-trip exercised local readers on synthetic data; PatchIt compatibility remains open.

## JR-195

Reject missing scores and invalid deadline context. **IN REVIEW**. JUnit RemediationTaskExportTest passed 2/2, including absent CVSS, inconsistent nomenclature, invalid named zone, numeric offset used as policy zone and reversed deadlines. The valid projection remained equal before and after rejection. The native Python suite initially accepted February 30 because the base jsonschema install lacked its optional date-time checker. Added an explicit calendar parser alongside the schema's UTC pattern. Repeated `python3 scripts/test-session-20-remediation.py` passed 3/3 and the legacy script passed 6/6. Rejections cover missing base score, invalid calendar date, missing zone and offset timestamp. Trusted source metadata and the signed downstream contract remain open.

## JR-196

Inventory finalized export and audit prerequisites. **DONE**. Verified against the Phase 10 tree and owning source that FindingReviewService implements scoped finalization, AccessPolicy and TenantGuard enforce LEAD_AUDITOR client/engagement grants for EXPORT_REMEDIATION, RemediationExportService projects identity only, and ReportApprovalService is a separate process-local report artifact precedent. No ExportRemediation page, live remediation endpoint, approved metadata snapshot adapter or durable remediation audit exists. Production migration stays V1 and V2–V13 are test-only. The owner must approve the snapshot, cross-tenant issuer and binding authority, privacy, retention and release path. No executable change in this source-only inventory.

## JR-197

Define finalized export and audit boundary. **IN REVIEW**. Specified one authorized offline create for a trusted scope and exact requested finding revisions. Treat the snapshot adapter as a trusted server-only read port. Require FINALIZED state and scoped original provenance for each selected finding. Reject an entire invalid selection. Record actor, scope, export ID, time, exact finding revisions, row count and SHA-256 with the bytes, and give each deliberate export its own ID. Download retrieves the saved file behind the same policy with no new audit entry. Readiness for durable production use requires a consistent snapshot and transactional file/audit store, approved disclosure/retention, and reviewed HTTP/CSRF if exposed.

## JR-198

Build scoped finalized remediation export and audit. **IN REVIEW**. Added the unregistered FinalizedRemediationExport service. It gates a consistent server-supplied snapshot with the existing export permission, requires an exact finalized revision and matching approved metadata binding, verifies source scope and exact source UUID membership, reuses the Phase 10 identity projector, and serializes a single immutable byte artifact with its audit receipt. Process-local synchronized create/download keeps bytes and receipt together and bounds retained exports. The actual source compiled with ECJ 3.42.0 on Java 21.0.13.1 alongside the real TenantGuard, ImportRepository, parser and dependencies, exit 0 with 16 existing compiler warnings. Rollback reverts the isolated class and tests. Live snapshot/asset authority, audit retention and failover, routes, UI, CSRF and approvals remain open.

## JR-199

Verify immutable export bytes and exact audit. **IN REVIEW**. JUnit Console 1.13.4 `--select-class io.muzoo.ssc.judgeit.service.FinalizedRemediationExportTest` passed 2/2. The scoped lead’s generated bytes matched the independent valid-finalized.json fixture after substituting only the assigned exportId. Audit recorded actor, scoped finding revision 7, one task, export time and independently recalculated SHA-256. Two deliberate creates produced distinct IDs and hashes. Repeated downloads returned the original bytes even after a caller mutated its own buffer. Initial local compile rejected a JsonNode.asObject call under Jackson 3.0.4; the corrected test used ObjectNode and reran successfully. No durable or authentic consumer use is established.

## JR-200

Verify export denial stale revisions and replay safety. **IN REVIEW**. Targeted Java 21.0.13.1 and ECJ 3.42.0 regression compiled the actual source and ran JUnit Console 1.13.4 against FinalizedRemediationExportTest, RemediationExportServiceTest and RemediationTaskExportTest. All 11 passed. Denied nonlead and revoked sessions, mixed organizations and cross-engagement provenance, stale finding and metadata revisions, unfinalized states, incomplete selections and mismatched log IDs. A denied create performed no snapshot read. Invalid selections took no capacity and did not change a previously exported artifact. Sixteen concurrent downloads returned identical bytes and receipt with one total source read. Native and legacy Python commands passed 3/3 and 6/6. Outcome is provisional until trusted adapters, durable audit, privacy and genuine consumer approval pass. Phase 10 CI regression and handoff reconciliation are next.

## JR-195 final review follow-up

Final source review found Java Instant could represent year 0000 while the native Python calendar validator rejected it. Aligned the native producer and schema on UTC dates in years 0001–9999 and added year 0000 and +10000 tests. Targeted Java aggregate passed 11/11 and the native Python suite passed 3/3.

## Verified session checkpoint

Executable head `06707304d5cc28655e1bb54e2a35965e063f7cc6`. [push CI](https://github.com/Edison3060/JudgeIt/actions/runs/46096899456) checked out this exact SHA. [draft PR CI](https://github.com/Edison3060/JudgeIt/actions/runs/46096903672) tested merge ref `0397b0541222b9192119cb5006e4a743fe39b5ae`; GitHub reported the same tree `3c47192d30d3efdefbed231cadb6dae103feea82` for both. CI passed 113 JUnit tests with zero failures, errors or skips on isolated PostgreSQL 16.16, 19 Vitest tests, the TypeScript/Vite build, the headless Chrome evidence smoke, three native and six legacy Python contract tests and prior policy/OpenAPI checks. The local targeted suite passed 11 JUnit tests. The local Maven attempt could not resolve the existing Spring Boot parent because of restricted DNS; CI Maven 3.10.2 ran the full build and suite.\n
### Sibling verification

The [PatchIt Phase 10 parser](https://github.com/Edison3060/PatchIt/blob/1dc6a22057365ba0ac2345f1dd88e9ee8b643356/backend/src/main/java/io/muzoo/ssc/patchit/ingest/TaskParser.java) has the same blob as the prior pin. A disposable Java 21.0.13.1 and ECJ 3.42.0 harness compiled that source and invoked `TaskParser.parse(raw, tenant, issuer)` with the synthetic tenant and issuer. The Session 19 fixture projected using `to_patchit_preview` supplied one row retaining the expected original finding and log UUIDs. The Session 20 native fixture returned `Unexpected JSON object shape` under the same trusted context. The harness exercised parser behavior in memory. Authentic cross-app evidence, a signed native format, durable ingest and audit review are still pending.\n
### Phase 10 and next session

Phase 10 has four DONE inventories and sixteen IN REVIEW steps. [PR #10](https://github.com/Edison3060/JudgeIt/pull/10) remains draft and stacked on unmerged Phase 09. Release requires approved native CVSS/SLA exchange, trusted issuer/tenant and assets, durable scoped snapshots and artifact/audit storage, privacy and human security/release acceptance. The prototype restricts one file to one trusted engagement and issuer. Any cross-engagement disclosure requires approval before wiring. Local development can continue. Session 21 is JR-201–JR-210 on `work/judgeit-phase-11`, to stack on this Phase 10 branch.\n
- JR-191 [f035bd5e26](https://github.com/Edison3060/JudgeIt/commit/f035bd5e2670fd10880c02754fbe0d6c475f28e4)
- JR-192 [b9228a625f](https://github.com/Edison3060/JudgeIt/commit/b9228a625fb9c3fd9fe1cdd0856c328d0156116e)
- JR-193 [7b9b48794a](https://github.com/Edison3060/JudgeIt/commit/7b9b48794a59468eb77317db65d2d0836687e719)
- JR-194 [8ac301c749](https://github.com/Edison3060/JudgeIt/commit/8ac301c7492d07ab734f187b24d0372bbe1239f2)
- JR-195 [4c1091cb4f](https://github.com/Edison3060/JudgeIt/commit/4c1091cb4f13469a34faa5a533f28dee78460e1b)
- JR-196 [b0b3a4d875](https://github.com/Edison3060/JudgeIt/commit/b0b3a4d87527211fdb7a5a3f4808ccb3f98fbbe7)
- JR-197 [63c21352d0](https://github.com/Edison3060/JudgeIt/commit/63c21352d05e7e7c192659ad71edf26929a0bdd4)
- JR-198 [db0380b567](https://github.com/Edison3060/JudgeIt/commit/db0380b56758ae9f5f4ae82ae715b475476f1803)
- JR-199 [b48a51ddeb](https://github.com/Edison3060/JudgeIt/commit/b48a51ddebee1f4713c78269cf6145e9ec6c69a9)
- JR-200 [ae12d0438e](https://github.com/Edison3060/JudgeIt/commit/ae12d0438e09a88578b47ea1c91cae0e1ebaecd8)
- JR-195 calendar review follow-up [06707304d5](https://github.com/Edison3060/JudgeIt/commit/06707304d5cc28655e1bb54e2a35965e063f7cc6)
