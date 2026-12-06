# JudgeIt: provisional cross-application integration ledger

This is the persistent reconciliation backlog for **PLogIt evidence import and JudgeIt → PatchIt tasks export**. The owner authorizes implementation using reasoned provisional assumptions while other apps are unfinished. **No entries are confirmed until the real producer and consumer are tested together.** Provisional contracts are not approval to rewrite producer-owned semantics or break deployed behavior.

After every JR involving another app, append/update the relevant entry and reference its ID from `STEP-LOG.md` and `SESSION-HANDOFF.md`. Carry the unverified integration obligation into the final session readiness verdict. A synthetic passing fixture is real evidence for *local fixture behavior only*, never for external interoperability.

## Entry template

### INT-001 | PROVISIONAL | JR-XXX | Interface or behavior

- **Scope:** PLogIt evidence import and JudgeIt → PatchIt tasks export
- **Producer / consumer:** PLogIt → PatchIt
- **Current ground truth:** Repo, file paths, commit SHAs and JSON examples actually inspected; state what is verified and what is inferred
- **Recommended assumption chosen:** Explain the interim behavior and why it is reasonable
- **Assumed contract:** Version, schema path, fields, identifiers, units, null/error behavior, UTC rules and ownership
- **Replaceable integration boundary:** Adapter/validator module and tests; never direct shared database writes
- **Fixture paths:** Synthetic producer/consumer input and expected output with reproducible commands
- **Actual local test outcome:** Command, environment, exit code, expected versus observed
- **Real producer/consumer verification:** PENDING until tested with real output; link evidence when eventually confirmed
- **Reconciliation task:** Specific future adaptation and owners, applicable JR IDs or GitHub issue
- **Status:** PROVISIONAL / CONFIRMED / SUPERSEDED, never implicitly upgraded
- **References:** STEP-LOG JR, decision ID, commit SHA and PR

## Existing provisional entries

_None recorded yet. Creation of this ledger does not mean any JR was attempted._

### INT-001 | PROVISIONAL | JR-011–JR-015 | Legacy PLogIt approved-log JSON

- **Producer / consumer:** PLogIt `JsonReportStrategy` / JudgeIt local-only importer.
- **Verified:** Canonical PLogIt `JsonReportStrategy.java`, `ExportService.java` inspected 2026-11-06; research source snapshot `28aa1561cb59637e954a08caf2a2ed068178a9fb`. Unversioned legacy JSON with numeric `engagementId`, `engagementName`, `exportedAt`, `totalLogCount`, `logs`. Log fields `id`, `createdAt`, `reviewState`, `tags`, `attachmentFilenames` and content/author fields. Only APPROVED and optionally EXPORTED logs. Filename `*-evidence.json`. No attachment bytes, manifests or producer-originated content hashes. Leader-only export modifies source state.
- **Assumption / version:** Consumer contract `plogit-legacy-v0.schema.json` documents the existing *unversioned* producer shape. The `judgeit.plogit.legacy.v0` marker is JudgeIt-local, not a field the producer supplies. Local context IDs `organization_id`, `client_id`, `engagement_id` are UUID strings and `issuer_namespace` matches `[A-Za-z0-9][A-Za-z0-9._:-]{0,79}`. They are never taken from the JSON. `source_log_id` equals producer log UUID. All event timestamps require an offset. Null text fields allowed where source fields are nullable. Parser treats unknown producer version as unsupported. `totalLogCount - len(logs)` is known excluded-count only and must not imply the content of omitted logs.
- **Replaceable boundary:** `tools/plogit_legacy.py` consumer-only byte validator and isolated tests. Planned Spring Boot adapter later; never a shared database/network call. A file-level SHA-256 and local canonical-log hash are JudgeIt computations, not producer-originated signatures, immutable attachment hashes or external chain-of-custody proof.
- **Limits:** 2,000,000 bytes, 1,000 logs, 100 attachment filenames per log, duplicate-key/UUID/path checks. Preserve untrusted Markdown without rendering. No evidence bytes for filenames. No persistence, HTTP/CSRF or import audit.
- **Local draft validation:** 2026-11-06, Python 3.13.5 and jsonschema 4.26.0 Draft202012Validator schema/fixture checks all passed, exit 0. No producer-generated test.\n- **Synthetic fixtures:** `fixtures/plogit-empty.json` and `fixtures/plogit-multilog.json` are **authored synthetic examples**, not exporter-generated fixtures.
- **Local fixture test:** `python3 -m unittest discover -s tests -v` Python 3.13.5 PASS 14 combined local test methods (6 legacy, 8 decision) after local source construction. No real producer output.\n- **Real producer verification:** PENDING. Obtain real empty, multi-log, nullable, re-export samples including real Jackson serialization, compare field-by-field, align schema/adapter and re-run security regression.
- **Reconciliation / owner:** PLogIt producer owner and JudgeIt consumer owner at JR-014 and later JR-061–080. Resolve provenance/privacy before real-data import. Do not label a local fixture pass as real interoperability.
- **Reference:** Session 02 STEP-LOG JR-011 through JR-015, DEC-2026-05.

### Session 02 reconciliation checkpoint | 2026-11-06 | JR-020
- INT-001 remains **PROVISIONAL**, not confirmed by synthetic schema and fixture tests.
- Field/version inventory remains `contracts/plogit-legacy-v0.schema.json`, locally labelled `judgeit.plogit.legacy.v0`, producer **unversioned**, source `engagementId`, `engagementName`, `exportedAt`, `totalLogCount` and `logs[].id/reviewState/createdAt/attachmentFilenames`; context-only UUID `organization_id`, `client_id`, `engagement_id` and `issuer_namespace` are not exporter fields. The local staging tool produces `sourceSha256` and `log_sha256` for JudgeIt-internal consistency, never producer-signed attachment integrity.
- Synthetic fixture paths: `fixtures/plogit-empty.json` and `fixtures/plogit-multilog.json`. Tests: Python 3.13.5 14/14 local unit methods and 2 JSON schemas/3 fixture validations PASS, exit 0. This is fixture behavior only.
- Future reconciliation: PLogIt owner supplies actual empty/multi/nullable exports and version/change policy; JudgeIt owner ports validator to authenticated Java import with tenant-scoped persistence, idempotency, provenance and audit. Privacy owner signs classification/retention. PatchIt future consumer contract is a separate unverified downstream obligation; current `OfflineAppHandoff.stagePatchItExport` remains an opaque provisional byte staging port with no invented PatchIt fields.
- Final Phase 01 PR #1 is draft/unmerged; real cross-app acceptance and application security tests remain **IN REVIEW**.

### Session 03 checkpoint | 2026-11-07 | JR-021–JR-030 | INT-001 stays PROVISIONAL
- **Producer / consumer:** PLogIt unversioned approved-log JSON → JudgeIt offline Python staging port remains unchanged. Source path `tools/plogit_legacy.py`, consumer schema `contracts/plogit-legacy-v0.schema.json` and synthetic empty/multilog fixtures. No actual PLogIt producer export has been obtained and no PatchIt task schema has been defined. Source UUID and filename-only attachment limitations have not been upgraded or invented. Counterpart PLogIt/PatchIt code was **not modified** by Session03.
- **Assumption / version / ownership:** JudgeIt-owned Spring Boot 4.1.2 / PostgreSQL16 / Flyway V1 **internal bootstrap marker only** is an independent implementation detail, not a version of the external JSON contract. No PLogIt identifiers, tenant UUIDs, issuer namespace or real evidence rows are persisted in V1. A later authenticated JudgeIt Java consumer can replace the Python staging adapter while preserving PLogIt's original source UUID, after signed policy and real sample reconciliation.
- **Local tests:** GitHub Actions 42339247689 on 607bac592, Java21/Maven3.10, 10 JUnit tests real isolated PG16, 37+16 JDK policy checks, 14 Python offline contract methods, 2 schema/3 synthetic fixture checks all PASS, exit 0. These prove only local synthetic pipeline and database bootstrap, **NOT** real producer/consumer interoperability.
- **Affected counterpart and future reconciliation:** PLogIt owner must supply approved real exporter examples and attachment policy; JudgeIt owner must implement authorized import, tenant scoping, idempotency/provenance and retention under future JR-061–080; PatchIt owner must approve separate outbound `remediation-tasks.json` contract at JR-181–200. Product/privacy owner must settle DEC-2026-04/06. Until then INT-001 **PROVISIONAL**, no real cross-app acceptance.
- **References:** SESSION-03-VALIDATION.md, STEP-LOG JR-021–030, Phase02 draft PR #2. No deployment, no cross-app DB/network access.

### Session 04 integration reconciliation | 2026-11-08 | JR-031–JR-040 | INT-001 still PROVISIONAL

- **Verified evidence:** Earlier verified PLogIt `JsonReportStrategy.java` and `ExportService.java` snapshot `28aa1561cb59637e954a08caf2a2ed068178a9fb`, mirrored current `Suite - Handoff Contracts and Evidence.md` / `Suite - To Be Scoped.md` inspected 2026-11-08. The real producer emits **unversioned** approved and optionally exported logs with original log UUIDs and attachment **filenames only**. No producer-owned image bytes, hashes, version, issuer UUID or signed evidence manifest may be inferred. No new PLogIt producer output was obtained in Session04.
- **Provisional JudgeIt schema/boundary:** `SESSION-04-DOMAIN-CONTRACT.md` v0, `fixtures/domain-valid-provisional.json` and invalid companion; exact local source namespace fields are `organization_id`, `client_id`, `engagement_id` UUIDs, `issuer_namespace` bounded string, `source_log_id` original PLogIt UUID, locally calculated `file_sha256`, `raw_log` synthetic JSONB; separate auditor `finding_id` UUID and composite-scope FK `finding_source_links`. This V2 lives **only** at `backend/src/test/resources/db/migration-provisional/V2__ci_domain_model.sql`, not normal main Flyway. Native Java IDs validate scopes. **No real offline-import adapter is wired to this DB**; existing `tools/plogit_legacy.py` is unchanged and remains the replaceable legacy-v0 staged adapter.
- **Assumptions:** A synthetic finding may cite multiple synthetic logs across engagements **within a client**; source key is (organization,client,engagement,issuer,source UUID), not guaranteed final producer semantics. No cross-client associations; UPDATE/DELETE/TRUNCATE synthetic source rejected. DEC-2026-04 classification/retention/sharing and DEC-2026-06 actual issuer registry, tenancy and cardinality are PENDING owner decision. No user-entered APPROVED flag authorizes them. Domain V2 and API contract are **not** production approvals.
- **Replaceable v1 API component:** `SESSION-04-API-CONTRACT.md`, `contracts/judgeit-api-v1-provisional.openapi.json`, `fixtures/api-v1-positive.json` and invalid companion; error/DTO classes tested with Jackson3 and HTTP health, no new accessible v1 data routes. Future HTTP auth, CSRF, ingress body checks, error policy approvals and live consumer contracts still needed. Version `v1` is JudgeIt-local, not a claim of PLogIt producer version.
- **Real local CI tests:** Full executable code/config SHA `57de00cc59524b14f040ac9f5c60bd25b4765c89`, GitHub Actions push `42469892200` and PR `42469894677` **SUCCESS**, Maven `verify` 17 JUnit including direct PostgreSQL16 SQL positive and negative tests, 5 Python Session04 synthetic fixture tests, previous Phase01/02 suites green. This establishes **synthetic constraint and API-helper behavior only**, not cross-app interoperation or production import. Earlier wrong Flyway history count failed CI `42469739793` and was fixed, retained in `SESSION-04-VALIDATION.md`.
- **Reconciliation/ownership:** PLogIt producer owner must provide authentic empty/multilog/nullable/export and re-export JSON plus attachment/issuer source policy (JR-061–080, JR-221–225). JudgeIt privacy/product owner must sign tenant/issuer retention/cardinality and forward migration backup/rollback review before real schema/import. Future JudgeIt auth implementation JR-041–060, per-row isolation/import audit JR-061–100; PatchIt owner must sign `remediation-tasks.json` schema/output JR-181–200 and genuine consumer fixture JR-226–230. No other application repository was edited.
- **References:** Session04 per-JR STEP-LOG JR-031–040, DEC-2026-09/10, SESSION-04-VALIDATION.md, draft Phase02 PR #2 stacked on draft Phase01 PR #1. Status remains **PROVISIONAL**, not CONFIRMED.

### 2026-11-09 | Session 05 local auth boundary (JR-042) | INT-001 unchanged PROVISIONAL
- No new PLogIt/PatchIt JSON fields or counterpart writes. Test-only identity `userId` and `organizationId` are JudgeIt-local synthetic UUIDs, not PLogIt source UUIDs. Planned guard restricts future access to original immutable source IDs without replacing them. Source `contracts/plogit-legacy-v0.schema.json`, real producer version unversioned; future real handoff and owner privacy approvals still pending. No cross-app test at this checkpoint.

### 2026-11-09 | Session 05 JR-041–JR-050 final | INT-001 PROVISIONAL, no external schema change
- Internal session prototype version `judgeit.auth.s05.v0` and tenant fixture `judgeit.tenant.s05.v0` use synthetic account/membership and generated opaque tokens only; these are not PLogIt exporter fields, not a producer migration and not PatchIt remediation contract. Prior unversioned PLogIt JSON source UUID retained by existing ownership policy, no source payload was imported in Session05, no external database or app touched. CI push 42675206317/PR 42675266615 pass 23 local JUnit; no authentic PLogIt/PatchIt integration, no cross-app acceptance. Future reconciliation remains real producer samples, owner retention and tenant policy, Java import/authorized scoped persistence at JR061–100, PatchIt schema and consumer tests JR181–200/221–230. Decision DEC-2026-11 engineering-only, owner DEC-2026-04/06 pending.

### 2026-11-11T12:58:53.139Z | Session 06 JR051–060, INT-001 still PROVISIONAL
- Local synthetic fixture versions `judgeit.request.s06.v0` and `judgeit.ui.s06.v0`; server session UUIDs and UI fields {authenticated,displayName,csrfToken} are JudgeIt provisional internal contracts, **not** PLogIt exporter fields, approved API or PatchIt schema. Existing `contracts/plogit-legacy-v0.schema.json` and offline staging adapter unchanged; original PLogIt source log UUIDs and filename-only attachments untouched. No counterpart repo, DB, file, producer or PatchIt export altered.
- Actual CI 43024239200/43024249043 on bf6b40a verifies 28 JUnit, 9 Vitest and prior synthetic offline JSON + TS/Vite; no actual producer JSON or authenticated HTTP/browser interoperability. Reconciliation: PLogIt owner must provide real approved-log exports/source-ID/attachment policy for JR061–080 and JR221–225, JudgeIt privacy owner sign retention/tenant/issuer and production Java import, PatchIt owner approve remediation contract JR181–200/226–230. INT-001 remains PROVISIONAL; no genuine cross-app acceptance.

### 2026-11-11T19:27:36.512Z | Session07 JR-062 provisional Java contract, INT-001 still PROVISIONAL
- **Counterpart:** PLogIt unversioned approved-log JSON, source snapshot 28aa156 and JudgeIt existing Python consumer schema/fixtures. No actual producer serialization or PatchIt consumer proof, no sibling repo writes.
- **Version/fields:** JudgeIt-local judgeit.plogit.legacy.v0, original numeric engagementId/log.id UUID, exportedAt/createdAt offset, selected/logCount gap, nullable fields and filename-only attachments; local organization/client/engagement UUID/issuer not provided by producer. SHA256 local-only. Replaceable Java parser and JUnit synthetic fixtures upcoming.
- **Validation:** Document and synthetic case file only at JR062; NOT an executed Java/JDBC/producer test yet. Future JR064/065 and 069/070 local CI, real exporter/owner policy reconciliation JR071–080/JR221–225. INT-001 remains PROVISIONAL.

### 2026-11-11T19:35:13.207Z | Session07 JR067 journal contract, INT-001 remains PROVISIONAL
- **Source:** PLogIt historical unversioned approved-log JSON snapshot 28aa156 and JudgeIt Python/Java consumer synthetic fixtures, not actual current producer exports. Ownership remains one-way PLogIt→JudgeIt only; no counterpart code or database writes.
- **Assumed version / fields:** judgeit.import.s07.test.v0 local-only; sourceApp=PLOGIT, producer numeric engagementId, preserved UUID log.id, local org/client/engagement UUID/issuer derived from trusted context only, file/log SHA256 local, batch UUID and omitted-count semantics; filename-only evidence, no bytes. SQL V3 strictly test-only planned.
- **Validation/debt:** At JR067 contract/fixture reviewed only, no JDBC or genuine producer test. Global file SHA unique across scopes conservative provisional choice requires owner/producer reconciliation. Future full auth/retention/JR071–080 and real samples JR221–225. INT-001 PROVISIONAL.

### 2026-11-11T19:46:58.297Z | Session07 JR061–070 final local CI checkpoint; INT-001 remains PROVISIONAL
- **Validated locally in CI:** Java21/Jackson3 offline parser `LegacyPLogItParser.stage(byte[])` and test-only PostgreSQL16 journal `ImportService/ImportRepository` on immutable local scope; source JSON unversioned, log UUID preserved, producer numeric engagementId kept separately, local computed file/log SHA256 and batchUUID, unknown omitted count, filenames without attachment bytes. Version labels `judgeit.plogit.legacy.v0` and `judgeit.import.s07.test.v0` local-only, not producer contracts.
- **Exact observation:** [GitHub Actions 43089617526](https://github.com/Edison3060/JudgeIt/actions/runs/43089617526) on executable SHA `9e24e8096bab202399f2b78f25dd2c2e0d08cd2a` SUCCESS, 40 JUnit no failures, including parser 6 and PG journal 6, all previous scripts and 9 Vitest/build green; no real exporter-generated fixture. Synthetic local cross-tenant exact-file replay denied, content conflicts atomic and concurrent duplicate no double inserts. Global file digest uniqueness provisional, no issuer authentication from untrusted JSON; altered bytes of an unsigned file are not verified producer origin.
- **Not confirmed:** Genuine producer/consumer schema compatibility, actual current exporter null/timestamp behavior and attachment policy, authenticated HTTP/CSRF/session/role/client isolation, retention/data classification/signed issuer policy, production Flyway migration/backup, security scanners, PatchIt integration. INT-001 stays PROVISIONAL, not acceptance. Future JR071–080, JR221–225 owner/PLogIt verification, JR181–200/226–230 PatchIt contract; no sibling repo edit. Draft phase04 PR #4 unmerged.

### INT-001 | Session 08 provisional upload assumptions

The consumer uses the legacy unversioned PLogIt export and isolated fixtures. A server-managed binding must associate the target JudgeIt scope and issuer with the expected producer engagement number before importing. This only checks the number in the file and does not authenticate exporter origin. Replace the binding and reconcile name/size/attachment handling with real PLogIt artifacts and owner-approved tenant, issuer and retention policy before any HTTP activation. File bytes are streamed into bounded memory for parsing, and attachment filenames are never resolved. Verify empty, nullable, repeat and multi-record exporter output and confirm excluded-state semantics with the producer.

Session 08 receipt and actor audit are JudgeIt-local and do not alter the PLogIt producer schema. Test V4 models successful attempts only and the receipt UI uses an injected submit handler in jsdom. Confirm actor visibility, audit retention and genuine authenticated transport before connecting it to any customer evidence flow.

Producer source follow-up (2026-11-22): [PLogIt main 0fce518](https://github.com/Edison3060/PLogIt/tree/0fce5181a2265af5b37a8621d0156eb2eace21f8) allows periods and leading underscores in exporter names, outside the provisional upload basename. A local safe rename preserves bytes. A real re-export can serialize the same source UUID with a different reviewState after export; the full-record digest may reject it. Keep that conflict behavior until owner-reviewed real exports establish a reconciliation rule. See SESSION-08-VALIDATION.md.


### INT-001 | Session 09 source evidence reader

The JudgeIt-local snapshot contract reads preexisting evidence using original IDs and the exact scoped journal. Its original log values and filename data come from the legacy parser and its local digests are import-time only. Disposable PostgreSQL synthetic coverage is planned. Proprietary issuer mapping and authentic PLogIt output, including nulls and re-exports, remain pending DEC-2026-04/06 and JR-221–225. See SESSION-09-EVIDENCE.md.


### INT-001 | Session 09 scoped read and display validation

Both Phase 05 CI runs passed on ccddc414ca623807f21911338302388c8ff60340. V2/V3 retain original IDs and import-time digests. EvidenceDetail keeps raw strings inert and presents filename metadata with missing-bytes disclosure. Current sibling serializer source agrees with the assumed fields, while genuine exporter fixtures and signed transport, issuer binding and privacy/retention remain pending. See SESSION-09-VALIDATION.md.

### INT-001 | Session 10 review and finding references

Session 10 uses the existing provisional PLogIt fixture parser and original source UUID from `fixtures/plogit-multilog.json`. Review rows and finding associations are JudgeIt-local. Local finding references use the V2 composite client/finding key and exact original evidence key. Producers and downstream schemas are unchanged. Local test evidence is in Phase 05 CI. Real PLogIt output, issuer mapping, re-export handling, privacy and authenticated delivery remain pending. Reconcile against JR-221–225 before any release. PatchIt serialization remains subject to Phase 10.

### INT-001 | Session 11 authored drafts

Disposable V6 reuses JudgeIt’s V2 evidence references. The fixture is the local legacy unversioned PLogIt sample at fixtures/plogit-multilog.json. An authoring scope binds organization, client, engagement and issuer, and the source UUID is stored unchanged. Stable finding UUID, DRAFT and revision are JudgeIt-local and do not redefine upstream or downstream JSON. Reconcile real producer output, issuer/re-export behavior and visibility under JR-221–225. PatchIt export and privacy/retention approval remain pending. See SESSION-11-FINDINGS.md.

### INT-001 | Session 12 lifecycle and grouping

JudgeIt-owned status, audit and grouping data do not extend legacy PLogIt JSON. `fixtures/plogit-multilog.json` provides same-scope observations, with original UUIDs and scope retained through V2 links. Asset and vulnerability IDs are locally assigned synthetic classification fixtures. Actual PLogIt exports do not establish those keys or approved cross-engagement visibility. Reconcile actual issuer/re-export behavior in JR-221–225, and keep PatchIt schema/visibility acceptance in Phase 10. See SESSION-12-FINDINGS.md.

### INT-001 | Session 13 CVSS provenance boundary

Scoring is JudgeIt-authored metadata. Disposable V9 stores assessments against the scoped finding UUID and revision. PLogIt synthetic evidence retains its original UUID and immutable snapshot. The calculator verification authorizes no cross-app exchange. Any candidate CVSS version/vector/score/nomenclature mapping to PatchIt remains subject to Phase 10 and genuine consumer validation. Reconcile PLogIt producer and issuer behavior in JR-221–225.

### INT-001 | Session 14 reference and priority boundary

V10 reference provenance and V11 priority history are local JudgeIt records. Synthetic cases retain original source UUIDs from fixtures/plogit-multilog.json. The local reference CVE is a test identifier without a catalog existence assertion. The original PLogIt fixture, import schema and PatchIt contract are unchanged. Phase 10 must reconcile reference, rationale and priority serialization and authorization with the real consumer. JR-221–225 still requires authentic exporter and issuer evidence.

### INT-001 | Session 15 SLA metadata

Test policy V12 and deadline records represent JudgeIt-owned metadata calculated from synthetic finding events. Legacy PLogIt evidence and source UUID interpretation stay under JR-221–225. Phase 10 must reconcile whether and how the actual PatchIt consumer reads policy version, timezone, event time, due instant and future exception history. These fixtures establish local behavior only and add no JSON fields.

### INT-001 | Session 16 SLA exception and target deadline

PLogIt evidence bytes and identifiers remain under the existing unversioned import. The JudgeIt-local `judgeit-sla-projection/0` stages sourceFindingId, policyVersion, sourceEventAt, dueAt and timezone with synthetic values. PatchIt's [Phase 08 intake candidate](https://github.com/Edison3060/PatchIt/blob/work/patchit-phase-08/contracts/patchit-judgeit-sla-v1.schema.json) expects whole-second UTC times and opaque policy version, disallows timezone and constrains full tasks to CVSS 3.1. Do not send this projection to that intake. Reconcile timezone/precision and CVSS with PatchIt in JR-181–200 and JR-226–230, and authenticate real PLogIt provenance in JR-221–225. No shared database or live delivery. Local persistence, projection and display tests will be recorded in SESSION-16-SLA.md. INT-001 remains PROVISIONAL.

### Session 17 report preview | INT-001 remains PROVISIONAL

The synthetic report fixture uses existing JudgeIt finding and source identity types. The internal provenance remains keyed by organization, client, engagement, issuer and source log UUID. The client-format preview uses only explicit publication copy and canonical reference identifiers. No attachment bytes are assumed from current PLogIt JSON. Authentic PLogIt samples and an approved disclosure policy remain required. The preview adds no PatchIt JSON field or producer behavior. See SESSION-17-REPORT.md and DEC-2026-33/34.

### Session 18 report approval and PDF | INT-001 remains PROVISIONAL

The synthetic report uses the existing scoped source UUIDs and records reviewer/revision/time on JudgeIt's side. The report renderer receives no attachment bytes and publishes no source UUID, raw log, PatchIt fields or links. Durable snapshot wiring, genuine PLogIt provenance and downstream PatchIt contract acceptance are unverified. The PDF is a JudgeIt client-report candidate independent of the offline JSON handoffs.

### INT-002 | PROVISIONAL | JR-181–JR-190 | JudgeIt → PatchIt remediation tasks

JudgeIt owns `judgeit-remediation/0`, the provisional offline schema and synthetic fixtures. It preserves native finding UUIDs and original source-log UUIDs, requires a UTC generation time, and emits only scoped opaque asset references and bounded scoring fields. PatchIt’s `TaskParser.java` at `1365a942174fb221b769eac1f4b9b83f881b7153` strictly accepts its own `patchit-judgeit/0` or `/1`, with exact root fields that exclude `generatedAt`. A separate synthetic /0 projection is a compatibility candidate. It omits the envelope timestamp and does not use /1 SLA authority fields. The JudgeIt file needs no shared database or network call.

JudgeIt and PatchIt need to reconcile the signed field and issuer/tenant bindings, trusted mapping authority, explicit evidence disclosure, finalized input selection, approved score/SLA and authenticated audit/export paths. Verify the exact approved version on both sides with authentic approved output and tenant-scoped staged import before release. INT-001 remains open independently.

Cardinality uses one row per finding UUID and exact scoped opaque outbound asset reference. PatchIt owns its durable asset and ticket UUIDs. DEC-2026-11-06-02 supports the identity direction. The JudgeIt mapping registry and live binding authority remain open. JudgeIt currently calculates CVSS 4.0 while the published PatchIt prototype parser accepts only CVSS 3.1 base vectors. Only synthetic /0 fixtures use those scoring fields here. No conversion or production interoperability is claimed. Owners must agree a version strategy and verify authentic finalized data, then reconcile authorization and audit under JR-191–JR-200.

Session 19 evidence: the pinned PatchIt preview was compiled and executed against the synthetic two-asset /0 projection. Two candidates retained both original UUIDs, ambiguous mapping deferred one candidate, foreign tenant and native-format files were rejected. No active issuer binding, authenticated staging persistence or approved real producer artifact was exercised. INT-002 remains PROVISIONAL.

### INT-002 | Session 20 native score and finalized export

JudgeIt’s provisional /1 uses native CVSS 4.0 and exact SLA fields, policy zone and curated text. Its schema and independent fixture are under contracts/. PatchIt’s pinned /0 and /1 parsers remain strict CVSS 3.1 consumers. The /0 fixture projection refuses the new format. Verify the approved native shape with the actual signed producer and authorized PatchIt intake under JR-226–230. Bind the snapshot, exact finalized metadata and trusted recipient tenant/issuer and asset references using approved server-owned data. The prototype commits an in-memory artifact and receipt together. It requires a durable transactional adapter, approved replay and retention policy and privacy acceptance before live use. INT-001 still requires authentic producer verification under JR-221–225.

### INT-002 | Session 20 sibling parser verification

The current PatchIt Phase 10 parser at `1dc6a22057365ba0ac2345f1dd88e9ee8b643356` is identical to the previously reviewed parser. The isolated source smoke accepted one legacy synthetic row and preserved both UUIDs. The same parser refused the native /1 sample. Preserve the single trusted engagement and issuer of the prototype until owners approve any cross-engagement disclosure and verify the durable producer and consumer adapters.

### Session 21 import and authorization regression

INT-001 and INT-002 remain PROVISIONAL. JudgeIt applies its existing legacy JSON intake cap to lengthless requests. The exact-cap sample is the existing synthetic PLogIt fixture with inert whitespace padding. Its file hash and both original log UUIDs were checked in the isolated journal. No new producer field, version, dataset or live binding was introduced. The receiver, trusted issuer/tenant scope and native PatchIt acceptance still need genuine cross-app evidence. See SESSION-21-SECURITY.md.

### Session 22 | Recovery and browser boundaries

INT-001 and INT-002 remain PROVISIONAL. The recovery SQL reuses PostgreSQL test migrations and a synthetic source UUID. The browser reuses the synthetic receipt fixture, with in-memory review state and a test session response. No producer, recipient, API, schema, trusted authority or production retention policy changed. The fixture-only report snapshot rehearses database restore mechanics. A durable report store and authentic interoperability remain open. See SESSION-22-RECOVERY-ACCESSIBILITY.md.

### INT-001 and INT-002 | Session 23 offline fixtures

INT-001 remains PROVISIONAL. The test models unversioned PLogIt serializer fields from `0fce5181a2265af5b37a8621d0156eb2eace21f8` and does not contact a producer or import an authorized export. It verifies the original UUIDs, absent media and unknown omitted states. Obtain a privacy-reviewed artifact from an authorized disposable PLogIt engagement and repeat the protected persisted JudgeIt flow with the trusted binding and UI warning.

INT-002 remains PROVISIONAL. The native JudgeIt /1 fixture validates on its own with CVSS 4.0 and exact SLA context. PatchIt phase 11 `cb38b859c868c33cc3d3680e45acac42237ce244` stages the synthetic /0 projection using the real parser and service plus its in-memory journal double. The parser, service, repository contract and journal double are byte-identical at the rechecked phase head `d35337c8394939d454b342bbe8ef6b5dfcc4c5d4`. Replay reused the receipt and unknown/native versions made no reservation. Reconcile a signed native format and verified trusted issuer, tenant, assets, scores and deadlines before a durable authorized staging run. Ticket creation was outside the exercised candidate boundary.

[Session 23 developer evidence](SESSION-23-HANDOFF-FIXTURES.md) and [Phase 12 draft PR](https://github.com/Edison3060/JudgeIt/pull/12).

### INT-001 and INT-002 | Session 24 release handoff

Both integrations remain PROVISIONAL. The release handoff format references separate exact-candidate attestations for authentic PLogIt export, trusted protected JudgeIt import and signed native PatchIt durable staging. It carries only sanitized references and never authenticates a claimed reference or exchanges data across applications. The prior synthetic legacy and native schema labels, fixtures and UUID expectations are preserved. See [release handoff](../operations/release-handoff.md) for the owners and acceptance steps.

### INT-001 and INT-002 | Production backend PR 1 milestone (`feat/production-backend`)

- **Backend implementation landed (still PROVISIONAL across apps):**
  - Production Flyway migrations `V14`–`V17` (`db/migration-prod`) backing organizations, BCrypt user accounts/self-registration (`SessionCsrfRepository` + `X-CSRF-Token`), workspaces/clients/engagements, PLogIt evidence ingest (`PLogItEvidenceParser` + `ProductionImportController`), immutable evidence review (`ProductionEvidenceService`), findings with CVSS v4.0, references, priority/SLA (`ProductionFindingsService`), PDF report generation/approval, and `judgeit-remediation/1` export (`ProductionReportExportController`).
  - `PLogItEvidenceParser` accepts normalized `PLogIt` `JsonReportStrategy` arrays (`members`, `inScopeTargets`, `tags`, `attachmentFilenames` as `[]` or nullable), dotted/`_`-prefixed `.json` upload names, and canonical log digest checks excluding mutable `reviewState`.
- **Verification scope & status:** Verified against PostgreSQL 16 integration tests (`AuthAndWorkspaceHttpTest`, `ProductionImportAndEvidenceHttpTest`, `ProductionFindingsReportsExportHttpTest`, `ProductionSchemaMigrationTest`). Both `INT-001` (`PLogIt -> JudgeIt`) and `INT-002` (`JudgeIt -> PatchIt`, awaiting `PatchIt` native `judgeit-remediation/1` consumer updates and the `JudgeIt` React frontend) remain **PROVISIONAL** until the full live 4-app end-to-end walkthrough succeeds.
