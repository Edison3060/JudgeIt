# Session 19 remediation contract evidence

Phase 10 stacks on Phase 09 at `3968996e35be919245768e96e94fe696aa80e77f`. Original roadmap and live GitHub controller govern JR-181 through JR-190.


## JR-181

DONE. Inventory producer schema prerequisites

Verified absence of JudgeIt’s producer schema and exporter at the Phase 09 head. Existing scoped Finding and FindingIdentity types preserve distinct organization, client and finding identifiers. Provisional CVSS/SLA and report approval exist, along with an opaque OfflineAppHandoff staging port. PatchIt phase 09 at `1365a942174fb221b769eac1f4b9b83f881b7153` has a strict TaskParser, explicit tenant/issuer binding and staged imports. It rejects additional root fields, including generatedAt. The latest parser accepts patchit-judgeit/0 and /1. Source inventory used GitHub Git Trees and exact-commit file reads for both repositories. Phase 09 release sign-off, approved producer fields, finalized source snapshot, privacy decision and trusted issuer/tenant registry remain open and belong to the JudgeIt and PatchIt owners. Database scope unchanged. No executable change in this checkpoint.


## JR-182

IN REVIEW. Specify provisional producer envelope and examples

Draft 2020-12 schema and positive/negative synthetic fixtures added under `contracts/`. The envelope carries schemaVersion, sourceApp, producerNamespace, tenantId, exportId, generatedAt and task rows. Require canonical lowercase UUID strings and at least one original source-log UUID. The synthetic CVSS v3.1 fields follow the existing PatchIt parser. The approved producer schema, tenant binding and release decisions remain open. Validation is recorded by JR-183–185. INT-002 records version reconciliation.


## JR-183

IN REVIEW. Validate bounded producer files and project PatchIt preview

Added the offline `tools/remediation_contract.py` validator and explicit /0 preview projection. It rejects duplicate JSON keys and nonfinite numbers, enforces canonical wire values and one-decimal score precision, and checks finding/asset keys. The output keeps provenance and scoring and omits only the producer-only generation timestamp while selecting PatchIt’s preview version. Local Python 3.12 and jsonschema 4.26.0 smoke validated the example score 9.8 and produced `patchit-judgeit/0`, exit 0. Remove the offline tool and contract to roll back; no endpoint, database or deployed transfer is involved. Owner-approved schema and tenant/issuer binding remain open.


## JR-184

IN REVIEW. Verify producer fixture and preview parity

Ran `python3 scripts/test-session-19-remediation.py` with Python 3.12 and jsonschema 4.26.0, 2/2 passed. The producer schema accepted the positive fixture and retained exact finding UUID, original log UUID, export UUID, UTC generation timestamp and decimal score. A repeated /0 projection yielded identical bytes and only the projected version and timestamp removal differed. Added this test to the existing isolated CI workflow for Phase 10 push and stacked PR. Consumer interoperability and governance require later acceptance.


## JR-185

IN REVIEW. Reject invalid producer files without producing output

`python3 scripts/test-session-19-remediation.py` passed 4/4 methods including unknown version, malformed shortened UUID, impossible timestamp, 1,001 rows, >1 MB, invalid UTF-8, NaN, Infinity, extreme exponent, extra evidence, duplicate key and overprecise score cases. All return stable categories. The unchanged valid projection before and after invalid cases verifies that this stateless tool publishes no partial result. No filesystem write or live error surface exists in the provisional module. Cross-app and release gates remain open.


## JR-186

DONE. Inventory finding and asset identity prerequisites

Reviewed `FindingIdentity`, `FindingSourceLink`, `SourceLogIdentity`, `FindingDedupService`, `OfflineAppHandoff`, CVSS/SLA and report approval source at the Phase 09 head. JudgeIt stores scoped finding/provenance links and has provisional finding grouping, but no authoritative outbound asset mapping or remediation exporter. PatchIt’s actual `TaskParser`, `AssetMatchService` and `ImportPreviewService` distinguish matched, unmatched and ambiguous scoped bindings. Its DEC-2026-11-06-02 approved the finding × durable tenant asset identity direction. Import roles, live mapping ownership and field-level approval remain open. Inventory verified against both pinned commit trees, including the V1 production and V2–V13 test-only migrations. No database change or executable claim.


## JR-187

IN REVIEW. Specify scoped finding and asset cardinality

Defined one row per finding UUID and exact opaque asset reference, using explicit organization/client-scoped bindings. Captured duplicate, ambiguous, missing and foreign cases and separated source meaning from PatchIt-owned asset/ticket UUIDs. PatchIt’s core finding × asset identity direction was approved. Wire fields and live binding/issuer/disclosure authority remain open. INT-002 now records the pinned parser and JudgeIt’s current CVSS 4.0 versus preview-only CVSS 3.1.


## JR-188

IN REVIEW. Project scoped finding and asset identities

Added unregistered `RemediationExportService` using the existing FindingIdentity and FindingSourceLink records. The service returns immutable identity rows, retains exact original IDs and references, ignores foreign bindings, and rejects ambiguous or duplicate mappings, mismatched provenance and over-limit batches. Isolated `javac` 21.0.13.1 compiled the new service and three existing domain source files, exit 0. No source persistence, API, scoring conversion or transfer wiring. Roll back by reverting the isolated service and tests. Trusted input and final acceptance remain open.


## JR-189

IN REVIEW. Verify one finding across two assets

Local JUnit console 1.13.4 ran `RemediationExportServiceTest`, 1/1 passed. `python3 scripts/test-session-19-remediation.py` passed 5/5. The synthetic two-asset file projects into two rows retaining the same finding and original log UUID. Compiled pinned PatchIt TaskParser, ImportedFinding, AssetMatchService and ImportPreviewService with Java 21.0.13.1 and ran `java -ea -cp harness/classes PatchItPreviewSmoke harness/preview.json phase/contracts/fixtures/session-19/two-assets.json`. Observed two PatchIt preview candidates for two distinct PatchIt UUIDs, preserved provenance, one deferred ambiguity with no asset resolution, and rejection of unprojected JudgeIt format and foreign tenant. This used real consumer source with synthetic inputs, no persistence, signed issuer or authentic finalized evidence.


## JR-190

IN REVIEW. Reject ambiguous assets and duplicate provenance keys

Isolated `RemediationExportServiceTest` passed 4/4 on JDK 21.0.13.1. Verified bidirectional ambiguity, duplicate asset bindings, repeated findings, duplicate pairs and log UUIDs, foreign scope, mismatched source links, and missing authorized bindings. Errors expose only stable categories; valid immutable results agree before and after failures. Python 3.12 `python3 scripts/test-session-19-remediation.py` passed 6/6 including duplicate finding/asset with changed dueAt. The pinned PatchIt preview smoke reran successfully and deferred ambiguity without selecting an asset. This candidate still needs signed mapping and schema, trusted finalized input, approved scoring and live acceptance. No database or ticket state was touched.
