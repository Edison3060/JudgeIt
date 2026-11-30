# JudgeIt: owner-reserved questions and engineering choices

The source Suite - To Be Scoped and Planning Questions contain **open** matters; do not interpret them as approved simply because they are documented. Add one entry per new or resolved decision; never silently modify the outcome.

## Owner decision entry template

### DEC-YYYY-NN | PENDING | JR-XXX | Title
- **Required owner question:**
- **RECOMMENDED ANSWER (first):** Best available option.
- **Why:** Verified source, constraints, reasoning, risks.
- **Alternatives and trade-offs:**
- **Blocked JR IDs:** Exact dependent steps; proceed with unaffected steps.
- **Owner answer / approval date:** Pending unless explicitly provided.
- **GitHub issue / commit / PR:**

## Routine engineering decision template

### YYYY-MM-DD | Engineering decision | JR-XXX
- **Chosen approach:**
- **Why / rejected alternative:**
- **Effect, tests and rollback:**
- **Source / GitHub commit:**

_No execution-session decisions are recorded yet._

### DEC-2026-01 | PENDING | JR-002 | JudgeIt role and permission taxonomy
- **Required owner question:** Which explicit roles exist (including who may administer users), which user actions each role may perform (import, review, score, approve, report, export, manage memberships), and are assignments organization-wide, per engagement, or per client?
- **RECOMMENDED ANSWER (first):** A small organization-scoped role set with separately authorized lead approval and client-scoped read-only access; server-side default-deny capabilities and explicit administrator authority. This is a proposal only, not an approved role enum.
- **Why:** Makes high-risk review and export permissions explicit and testable without relying on client UI restrictions.
- **Alternatives and trade-offs:** Global roles are simpler but weak for client isolation; engagement-only roles resemble PLogIt but complicate cross-engagement findings; a custom-permission model is flexible but much harder to audit.
- **Blocked JR IDs:** JR-002, JR-003, JR-004, JR-005; also role-dependent JR-007–JR-010.
- **Owner answer / approval date:** Pending.
- **GitHub issue / commit / PR:** Session 01 branch, JR-001 checkpoint.

### DEC-2026-02 | PENDING | JR-002, JR-007 | Tenant boundary, sensitive evidence and record-access policy
- **Required owner question:** What organization/client/engagement tenancy boundary applies, who may see pentest evidence and final reports, and what retention/redaction/deletion rules govern imported evidence?
- **RECOMMENDED ANSWER (first):** Separate organization-owned tenant data with explicit client/engagement access grants; deny cross-tenant reads/writes/exports on the server. Defer retention durations and evidence classifications until the owner selects them.
- **Why:** Avoids silent cross-customer visibility, protects source provenance, and permits meaningful negative authorization fixtures.
- **Alternatives and trade-offs:** Single-tenant deployment simplifies data isolation but limits hosted multi-customer use; a shared global client namespace is lower effort but risks disclosure; hard-coded retention is unsafe without privacy approval.
- **Blocked JR IDs:** JR-002–JR-005 and the detailed tenancy/credential portions of JR-007–JR-010.
- **Owner answer / approval date:** Pending.
- **GitHub issue / commit / PR:** Session 01 branch, JR-001 checkpoint.

### 2026-11-06 | Engineering decision | JR-006
- **Chosen approach:** Keep the existing JudgeIt-only Postgres service; bind dev DB host port to `127.0.0.1`; clear the inherited mapping in production with Compose `ports: !reset []`. No app data schema or foreign integration introduced.
- **Why / rejected alternative:** Ordinary `ports: []` does not reliably clear published mappings under Compose merge; retaining `5432:5432` binds all host interfaces. Official Docker documentation accessed 2026-11-06: https://docs.docker.com/reference/compose-file/merge/ and https://docs.docker.com/reference/compose-file/services/ .
- **Effect, tests and rollback:** Static pre/post text assertions passed; `docker compose config` not executable in current runtime, and no live ports were tested. Rollback can revert the two Compose edits if merging is incompatible, but restoring public host binding is not recommended. Validate minimum installed Docker Compose support for `!reset` before deploying.
- **Source / GitHub commit:** `work/judgeit-phase-01`, JR-006 checkpoint.

### DEC-2026-03 | PENDING | JR-007 | Local ownership interface and source namespace
- **Required owner question:** For JudgeIt records, is the security boundary organization + client + engagement, which source issuer identity accompanies preserved PLogIt log UUIDs, and what secrets/credential ownership and retention model governs imported evidence?
- **RECOMMENDED ANSWER (first):** Use a JudgeIt-owned database account with no grants to other app stores, preserve original log UUIDs as foreign provenance references under a separately approved tenant/issuer namespace, and give local findings distinct native IDs. Keep transfer offline and one-way. Exact namespace fields and retention durations still require owner approval, not auto-generation.
- **Why:** Supports source UUID integrity, collision isolation and testable cross-tenant constraints without cross-application queries or producer changes.
- **Alternatives and trade-offs:** A single shared namespace is easier but creates collisions and cross-client risk; separate per-customer databases increase operational costs; cross-app DB access contradicts Suite Master and is not an acceptable baseline.
- **Blocked JR IDs:** JR-007–JR-010 plus later data-model and import tasks; DEC-2026-02 remains independently required.
- **Owner answer / approval date:** Pending.
- **GitHub issue / commit / PR:** Session 01 JR-007 checkpoint.

### 2026-11-06 | OWNER APPROVED RECOMMENDED DIRECTION | DEC-2026-01, DEC-2026-02, DEC-2026-03
- **Owner response:** "Do what you recommend, then proceed until the step you are supposed to." Applied to the three previously presented recommendations for organization-scoped roles, explicit client/engagement grants, standalone JudgeIt database and provenance namespacing.
- **Scope of approval:** Direction and a bounded synthetic test implementation within Session 01, JR-001–JR-010 only. Conservative proposed role-action matrix in SESSION-01-CONTRACTS.md is an engineering policy baseline, not authorization to deploy or handle real customer evidence without separate policy review.
- **Still pending explicit owner decisions:** Retention/deletion durations, evidence classifications and client-sharing exceptions, canonical issuer registry, finding-to-evidence cardinality, any PLogIt producer schema changes, and production authorization. Do not infer fields in the unversioned producer export.
- **Decision register resolution:** DEC-2026-01/02/03 original PENDING entries above are superseded **for their recommended directions only** by this record; undecided details remain open.
- **GitHub checkpoint:** work/judgeit-phase-01 JR-002.

### DEC-2026-04 | PENDING | JR-004, JR-005, JR-009, JR-010 (integration) | Data retention and real-evidence authorization before live use
- **Required owner question:** Which source evidence classifications, sharing permissions, lawful retention periods, redaction/deletion triggers and record-level issuer registry apply before real customer imports?
- **RECOMMENDED ANSWER (first):** Do not process real customer evidence until the owner signs a classification-specific retention and client-sharing policy. Implement it later as a configurable, versioned policy with audit evidence. Continue synthetic domain tests meanwhile.
- **Why:** Neither unlimited retention nor an arbitrary expiration period can be inferred from the currently approved architecture. Customer evidence can be highly sensitive.
- **Alternatives and trade-offs:** Indefinite retention is easier but creates privacy risk; an arbitrary fixed 30/90-day purge may destroy evidence prematurely; per-customer policy adds complexity but best reflects business/legal requirements.
- **Blocked JR IDs:** Real-data/persistent authorization acceptance in JR-004, JR-005, JR-009, JR-010 and subsequent import/report work; synthetic domain work is not blocked.
- **Owner answer / approval date:** Pending. The owner's 2026-11-06 approval of direction expressly did not specify retention durations.
- **GitHub issue / commit / PR:** work/judgeit-phase-01 JR-010.

### 2026-11-06 | OWNER DIRECTIVE | External RES applications are no longer development blockers
- **Owner instruction:** "For anything that is block due to other Applications, just do it assuming what you think and how you think that application works and connect to your application. I will merge the features together later. I don't want anything to be blocked right now."
- **Decision applied:** Continue JudgeIt implementation with **explicitly provisional** local adapter interfaces and synthetic fixtures wherever PLogIt/PatchIt/GaugeIt are unavailable; track assumptions in `EXTERNAL-APP-ASSUMPTIONS.md` and reconcile producer-consumer contracts at the owner's eventual merge. External apps alone must never force a JR status of BLOCKED.
- **Technical implementation:** `OfflineAppHandoff.java` stages already selected PLogIt logs and already rendered JudgeIt remediation output behind existing role and offline-transfer policies. No invented PLogIt field, PatchIt schema, external HTTP call, shared database, or production deployment. GaugeIt has no direct JudgeIt edge.
- **Trade-offs:** Local tests allow independent progress, but do not prove real producer/consumer compatibility. Synthetic assumptions may require revisions when real fixtures become available; do not mislabel an adapter mock as a live integration.
- **Unchanged internal gates:** A missing JudgeIt backend, actual persistence/auth checks, privacy controls or other unexecuted acceptance criterion remains IN REVIEW, not DONE. DEC-2026-04 retention/privacy remains deferred for real customer data and does not block synthetic development.
- **Scope:** Session 01 only, JR-001–JR-010. No JR-011, phase merge or production work authorized in this follow-up.
- **Branch:** `work/judgeit-phase-01`, checkpoint `JR-010` follow-up.

### 2026-11-06 | Engineering decision | JR-011–JR-013 | DEC-2026-05
- **Chosen:** Accept current unversioned PLogIt approved-log JSON via a consumer-labelled legacy-v0 schema, strict offline Python validator and local synthetic tests. No permanent customer data or production importer.
- **Why:** The real PLogIt exporter is unversioned and changes log state. Python stdlib gives an isolated testable contract tool before the Spring implementation steps JR-021 onward. An imagined self-contained evidence-pack or immediate upstream schema migration would be inaccurate.
- **Alternative / trade-off:** Use Jackson/Spring immediately, but the application build and signed tenancy/privacy requirements do not yet exist. Later port to a Java server-side adapter with equivalent negative tests.
- **Effect and rollback:** Delete `tools/plogit_legacy.py`, provisional schema and fixtures. INT-001 tracks real exporter fixtures, issuer/attachment semantics and acceptance. No backend migrations.
- **Security:** Imported source logs remain distinct from auditor-authored findings; source IDs preserved, no attachment bytes claimed. No URL/DB calls.
- **Reference:** https://json-schema.org/draft/2020-12 checked 2026-11-06, canonical PLogIt JsonReportStrategy.java inspected 2026-11-06.

### DEC-2026-06 | PENDING | JR-016–JR-020 | Product decisions before persistent schema
- **Required owner question:** Approve finding-to-log cardinality; customer/issuer namespace; CVSS v4.0 vs v3.1 representation and risk priority; SLA calendar/exception rules; lead-approved reports and redaction; evidence classification, retention and sharing.
- **RECOMMENDED ANSWER:** Separate finding UUID from multiple source log UUIDs, scoped organization/client/engagement issuer namespace, exact CVSS version/vector and score, versioned UTC SLA policy, lead-reviewed report/export, and fail-closed real-evidence processing until privacy approval. These are reversible *proposals for synthetic tests*, not approvals for a database schema or legal retention.
- **Why:** Prevent silent tenant-policy, severity, clock and privacy changes. These owner-owned decisions can materially change migrations, API and downstream PatchIt payloads.
- **Alternatives:** One-to-one finding/log simpler but loses multi-evidence reasoning; global namespace risks disclosure; hardcoded SLA holidays and indefinite retention are unsafe without approval.
- **Affected:** JR-017–JR-020 for production acceptance and future JR-031–040, 061–080, 121–160, 161–200. Work independent synthetic gate now; do not merge phase/production data.
- **Owner approval:** Pending. Source `SESSION-02-DECISION-CONTRACT.md` and `Suite - To Be Scoped.md`. No irreversible migration.

### 2026-11-06 | Engineering decision | JR-018 | DEC-2026-07
- **Chosen:** Versioned local JSON decision register with a fail-closed semantic gate. A separate independently verified `approved_refs` argument must match every required APPROVED row before enabling future migration. The authenticated owner verification service is future work and does not yet exist.
- **Why:** Treating a user-edited `APPROVED` status as approval would bypass protected tenant/privacy/product choices. Reject implicit defaults, cross-app writes, unauthenticated self-approval, and schema migration in this Phase 01 slice.
- **Alternatives/trade-offs:** A hard-coded owner-approved policy list is easier but cannot be proven from repo evidence. A new Spring approval API would be premature before the authentication foundation. Current JSON tool tests mechanics only.
- **Effect/tests/rollback:** Python 3.13.5 14 synthetic unit test methods PASS; remove `tools/decision_gate.py` to roll back with no migrations. DEC-2026-06 remains PENDING.

### 2026-11-07 | DEC-2026-08 | ENGINEERING APPROACH SELECTED | JR-022 and JR-027
- **Choice:** Use supported Spring Boot 4.1.2 / Java21 / Maven for the executable JudgeIt backend and Spring Security default-deny around a single database-backed `GET /api/health`; use an independent PostgreSQL16 database and Flyway for versioned bootstrap metadata in JR-027–030. This is a reversible engineering decision, not a signed data/tenancy/privacy policy.
- **Why:** Boot 3.5.16 reached final OSS release June 2026; Boot4.1.2 released October 23, 2026 and Java21 is supported. PLogIt uses Boot 4.1.1 but no source or database sharing. Flyway PostgreSQL support needs database-specific module; migrations must be versioned and validated. Limit first migration to internal marker, not unapproved source logs/findings.
- **Alternatives weighed:** Staying on archived 3.5.16 risks no OSS patches; Boot 4.2 release candidate is not stable; H2-only tests misrepresent PostgreSQL behavior; Hibernate schema auto-update is unsafe; direct PLogIt DB access violates independence. Reject all.
- **Gates:** Owner must separately resolve DEC-2026-04/06 before real evidence retention, domain schema or phase merge; no production deploy. CI with ephemeral PostgreSQL and negative startup/migration probes required. References: official Spring release/requirements/build docs and https://docs.spring.io/spring-boot/how-to/data-initialization.html, accessed 2026-11-07.

### 2026-11-08 | DEC-2026-09 | ENGINEERING-ONLY PROVISIONAL | JR-031–JR-035
- **Recommendation selected:** Define tenant-scoped source and finding identifiers with composite PostgreSQL16 FKs and immutable source trigger; execute **only in CI-test schemas** using a Flyway V2 resource under `src/test/resources`, never production migrations. Source UUID never rewritten; finding UUID separately owned. Multi-source-per-finding only provisionally within a single client.
- **Reason:** Tests can prove cross-tenant isolation and integrity without silently approving owner-owned issuer, tenancy, retention or cardinality policies. A production V2 would be an unauthorized potentially irreversible data decision.
- **Alternatives:** Insert V2 into normal Flyway migrations (rejected until signed policy); avoid all SQL (rejected because cannot verify integrity); shared PLogIt DB (prohibited).
- **Owner decisions:** DEC-2026-04 and DEC-2026-06 remain PENDING for real data and production. Future reconciliation: owner-approved policy, migration/backup review and true PLogIt export test. INT-001 PROVISIONAL unchanged.

### 2026-11-08 | DEC-2026-10 | PROVISIONAL API v1 convention | JR-037–JR-040
- **Choice:** Stable `version/data/error` JSON envelope for future authenticated `/api/v1` endpoints, limited page 0–100000/size 1–100, 1MiB UTF-8 body cap, explicit 400/401/403/404/409/422 and generic unexpected 500. Keep existing GET health unchanged and all non-health HTTP denied.
- **Why:** Reversible DTO/validation code can be tested now, while exposing a new route before role/CSRF/tenant review would weaken security. The authentic API consumers and approval are not known.
- **Alternatives:** New public v1 test endpoint (rejected: unauthorized exposure), changing legacy health path/response (rejected: regression), exposing exception strings (rejected: leak).
- **Approval debt:** DEC-2026-04/06, auth and true endpoint semantics, ingress body-size enforcement, published OpenAPI and security scans remain gates; no runtime privilege expanded.

### 2026-11-09 | DEC-2026-11 | ENGINEERING-ONLY AUTH PROTOTYPE | JR-042–JR-050
- **Recommended reversible choice:** Use Spring BCrypt verifier with no preloaded users, a bounded 30-minute in-memory server-side opaque session registry with rotation and revocation, and tenant grants resolved only through a server-owned membership interface. Keep all non-health HTTP routes denied and no production migration; use synthetic fixtures.
- **Reason:** Real auth/tenancy signup policy is unapproved; this permits meaningful unit-level security verification without creating a privileged public route or permanent customer data. It is neither a production session store nor cross-instance session support.
- **Alternatives rejected:** Anonymous public signup; trusted posted tenantId/userId; browser localStorage role/token; direct shared PLogIt DB; production V3 identity migration without privacy/owner approval.
- **Owner decisions:** Approve invitation/login/recovery/MFA, session/cookie/CSRF/lockout and active membership/storage and access model; DEC-2026-04/06 remain PENDING. Never treat this DEC as external signoff.

### 2026-11-09 | Session 05 final DEC-2026-11 verification checkpoint
- Chosen engineering-only BCrypt and SHA-256-indexed in-memory session/tenant guard compilation and synthetic tests verified by push CI 42675206317 and PR CI 42675266615 on executable SHA 60f79fd20b48f14a5f03ea069af9a84cca669c45. Maven 23 JUnit PASS. This is **not owner acceptance** of tenancy, signup, session duration, cookie policy, server-scoped data access or release gates. No production schema, public HTTP auth route or shared DB access. Phase03 PR #3 remains draft. Owner DEC-2026-04/06 still PENDING.

### 2026-11-11T12:39:13.991Z | DEC-2026-12 | ENGINEERING-ONLY request guard and client shell | JR-052–060
- **Choice:** Stage fail-closed session-bound HMAC CSRF, 8/min per server-resolved actor and bounded stream validation (1MiB JSON, 2MiB raw upload), plus a React18/Vite6 protected shell with safe offline/unauthenticated fallbacks. These are testable provisional contracts, not production values or an authorization bypass.
- **Why:** No owner-signed cookie/login, tenancy, upload scanner, evidence retention, real HTTP auth or client route exists. Keep default denyAll while testing independent controls. Alternative unrestricted upload or a fixture login API would broaden the attack surface prematurely.
- **Owner gates:** DEC-2026-04/06 privacy and tenant policies; actual auth/cookie/CSRF/origin, login/signup/recovery, quota and upload policy; client brand/accessibility acceptance and end-to-end browser/HTTP. No production migration; INT-001 remains provisional.

### 2026-11-11T12:58:53.139Z | DEC-2026-12 Session 06 reviewed verification and gates
- Engineering-only prototype code SHA bf6b40a36d490cd5051db5ba9e82ea0073ae34ae; push CI 43024239200 and PR CI 43024249043 SUCCESS (28 JUnit, 9 Vitest, TS/Vite build). Tests verify isolated code and synthetic browser replies, not approved public HTTP cookies, data authorization, AV uploads or real producer ingestion.
- Maintain Spring health-only denyAll and no production migration. Owner DEC-2026-04/06 privacy/tenancy/issuer and signed session/cookie/CSRF/rate/upload scanning still pending. No phase merge or release. Design DEC-2026-12 is **not owner sign-off**.

### 2026-11-11T19:27:36.512Z | DEC-2026-13 | PROVISIONAL offline Java parser | JR-062–065
- **Recommended engineering choice:** Mirror PLogIt's unversioned legacy approved-log JSON in a standalone bounded Java 21/Jackson3 parser, preserving original log UUIDs, locale-independent offset timestamps, nullable fields and excluded-count caveat. Keep all HTTP private routes denied and production Flyway V1 only.
- **Why / rejected alternatives:** Do not require a future producer schemaVersion, fabricate attachment evidence, assume tenant IDs from untrusted JSON or enable imports before privacy/auth policy; no cross-app DB or network.
- **Gates:** Real producer fixtures, retention/security review and issuer/tenant authorization DEC-2026-04/06 pending. This is not owner approval. Synthetic tests planned JR064/065. Rollback remove isolated Java adapter.

### 2026-11-11T19:35:13.207Z | DEC-2026-14 | PROVISIONAL test-only immutable source journal | JR-067–070
- **Recommended reversible choice:** Add version V3 only to PostgreSQL16 disposable CI migration resources with composite scoped source key, immutable batch ID, local file/log SHA256 and FK batch/source association. Same exact file bytes in the same scope are idempotent, across scopes rejected by global file digest index; altered content for an existing source UUID triggers full transaction rollback. No HTTP writer or migration to production.
- **Why:** Existing V2 test-only tenant FK/immutable trigger is available, but real PLogIt issuer and privacy retention are unsigned. Defers irreversible schema and live evidence while testing conflict semantics. Reject shared DB, incoming JSON tenant trust and silent source overwrite.
- **Alternatives/tradeoff:** Global file SHA across tenants may falsely prevent legitimate independent identical exports, but errs on no cross-tenant exact-file replay in test-only flow. This is not a substitute for signed issuer provenance or authorization and must be revisited under DEC-2026-04/06 before production. No owner approval claimed.
- **Expected verification:** Real PG16 CI positive/negative/parallel tests JR069/070; hypothetical rollback drops disposable schema. INT-001 remains PROVISIONAL, never upgraded by local tests.

### 2026-11-11T19:46:58.297Z | Session07 final reviewed engineering-only validation | DEC-2026-13/14
- After JR066 Jackson3 import repair and JR068 hostile-fixture correction, final executable SHA 9e24e8096bab202399f2b78f25dd2c2e0d08cd2a, push CI 43089617526 SUCCESS (40 JUnit and 9 Vitest, Vite/TypeScript build). The local SQL V3 remains test-only, Spring Boot denies all private endpoints, source UUID and unversioned producer contract preserved. Owner DEC-2026-04/06 and real producer samples unresolved, INT-001 PROVISIONAL. Draft PR #4 open/unmerged, no production or external acceptance signed. Engineering-only design may change after policy decisions.

### DEC-2026-15 | PROVISIONAL | JR-072–075 | Bounded upload boundary

Use the existing session mutation gate and tenant guard with an explicitly server-resolved engagement, issuer namespace and expected producer engagement ID. Keep upload code detached from Spring request routing until issuer, membership, transport and privacy controls are approved. A raw JSON byte stream keeps this independent of multipart and storage vendor decisions. Attachment references are metadata only. See SESSION-08-UPLOAD-CONTRACT.md.

### DEC-2026-16 | PROVISIONAL | JR-077–080 | Atomic import receipt and actor audit

Put successful attempt audit rows in the same disposable PostgreSQL transaction as the import batch and source links. Give replay a distinct event so idempotent evidence and actor attribution remain independent. Defer durable rejected-attempt logging, real identity directory and activity visibility until DEC-2026-04/06. Use an isolated UI with injected submit handler to avoid enabling private HTTP before authorization review. See SESSION-08-AUDIT-CONTRACT.md.

### Session 08 engineering acceptance | 2026-11-22

The provisional upload and atomic audit design passed isolated PostgreSQL and jsdom checks on the final executable commit. Maintain the private HTTP boundary and test-only V4. Owner DEC-2026-04/06 remains open for actor visibility, issuer mapping, auth, privacy and retention. See SESSION-08-VALIDATION.md.


### DEC-2026-17 | PROVISIONAL | JR-082–085 | Read-only source snapshot

Reuse the V2/V3 journal and existing TenantGuard for an unregistered scoped read. Return original source values and first import provenance. Keep the raw journal unchanged and defer private transport under DEC-2026-04/06. See SESSION-09-EVIDENCE.md.


### DEC-2026-18 | PROVISIONAL | JR-087–090 | Inert evidence display

Render evidence with React text nodes. Preserve Markdown syntax and link destinations for audit inspection while keeping navigation and media inactive. A rich renderer would require a maintained sanitizer, a URL policy and explicit display/privacy approval. Keep rendering entirely in the isolated component. See SESSION-09-EVIDENCE.md.

### DEC-2026-19 | PROVISIONAL | JR-091–095 | Separate review decisions

Use exact-scope versioned append records for auditor decisions. This keeps PLogIt source votes independent and prevents competing decisions based on the same revision from silently overwriting each other. LINKED requires a persisted association. The owner still needs to approve review permissions, retention, real transport and issuer scope. See SESSION-10-REVIEW.md.

### DEC-2026-20 | PROVISIONAL | JR-096–100 | Scoped association reads and writes

Keep the V2 composite relationship and the immutable source key. Resolve the scope once before link writes and reads. A read lists only links for the authorized engagement and issuer. Keep link and disposition writes independent. The owner still needs to approve finding cardinality, reviewer policy and final transport. See SESSION-10-REVIEW.md.

### DEC-2026-21 | PROVISIONAL | JR-102–105 | Disposable finding authoring

Extend the existing V2 identity in a test-only migration. Reuse the V2 association and source key atomically. Use a unique actor/scope/request constraint to reject retries and leave existing V2 fixtures without inferred scope. Owner approval remains open for promotion scope, draft fields, retention and replay policy. See SESSION-11-FINDINGS.md.

### DEC-2026-22 | PROVISIONAL | JR-107–110 | Guarded authoring service

Reuse TenantGuard’s current REVIEW_FINDING permission and scope SQL to the exact authoring engagement and issuer in disposable V6. Use expected revision compare-and-set for safe updates by multiple authorized auditors. Keep HTTP disabled until actual membership, draft visibility and CSRF are approved. Existing V2 associations remain separate. See SESSION-11-FINDINGS.md.

### DEC-2026-23 | PROVISIONAL | JR-112–115 | Finding lifecycle

Use a scoped auditor submission and an independently authenticated scoped lead for finalization. Allow lead withdrawal only from review. Freeze authored content once submitted. Record only minimal transition metadata in the disposable audit. Owner approval remains open for reviewer independence, transition policy, audit visibility and retention, and authenticated transport.

### DEC-2026-24 | PROVISIONAL | JR-117–120 | Explicit finding grouping

Bind a scoped canonical vulnerability/asset pair only when an authorized reviewer explicitly classifies two exact-scope observations and one is already linked to the draft. Persist the pair with the existing UUID. Reject competing claims, changed classification and repeated evidence additions. Defer canonical identity registration, cross-engagement/issuer grouping, recurrence, multi-asset consolidation and audit visibility to owner review.

### DEC-2026-25 | PROVISIONAL | JR-122–125 | CVSS assessment contract

Preserve the exact CVSS v4.0 vector and separate Base and contextual scores. FIRST Table 23 defines accepted metrics and order. Carry engine provenance. Existing findings start unscored. Owner approval remains open for the durable schema, v3.1 intake and assessment visibility/retention. See SESSION-13-CVSS.md.

### DEC-2026-26 | PROVISIONAL | JR-127–130 | Finding scoring adapter

Pin the verified Java calculator behind strict FIRST validation. Use existing Draft revision compare-and-set and an atomic V9 assessment insert. Keep successful past assessments for uncertainty-free readback in the disposable schema only. Owner approval remains open for production activation, history/retention, version support, HTTP/CSRF and assessment visibility. See SESSION-13-CVSS.md.

### DEC-2026-27 | PROVISIONAL | JR-132–135 | Finding references

Use exact catalog link forms and typed source metadata. The stated verification date records auditor provenance. Scope and edit checks reuse finding authoring. Catalog and retention policy, authoritative identifier verification and HTTP/CSRF remain with the owner. See SESSION-14-SCORING-METADATA.md.

### DEC-2026-28 | PROVISIONAL | JR-137–140 | Risk priority and override audit

Keep a separate scoped priority history keyed by the same finding revision used by concurrent authoring. Require the lead action and a rationale for every decision. Keep received evidence and CVSS immutable across priority operations. Rejected operations log only stable outcome codes. The owner must approve durable history and rejection audit, rationale access, retention and SLA policy before any live use. See SESSION-14-SCORING-METADATA.md.

### DEC-2026-29 | PROVISIONAL | JR-142–145 | SLA policy version

Test policy versions in disposable PostgreSQL. Retain exact versions and bind them to organization and client. Prefer explicit risk priority and explicit calendar basis. The product owner must approve event, priority mapping, tenant policy authority, timezone, holidays and exception rules before live activation. See SESSION-15-SLA.md.

### DEC-2026-30 | PROVISIONAL | JR-147–150 | Deadline arithmetic

Keep the arithmetic in test sources until the authorized event, priority rules, deadline persistence and visibility are approved. Exercise fixed clocks and exact policy keys. Separate elapsed UTC durations from policy-local business dates. Reject unsupported pauses, impossible timestamps and overflow. Owner approval of the actual event source, calendar, timezone semantics and exception authority remains open. See SESSION-15-SLA.md.

### DEC-2026-31 | PROVISIONAL | JR-152–155 | Scoped extension ledger

Keep a disposable immutable assignment and append-only revisioned extensions. The existing scoped finalization permission is the closest prototype guard for a designated lead. A dedicated authority, rationale visibility, reassignment, reclassification, permissible extension bounds and retention require owner review. The experiment has no HTTP routing or production migration. See SESSION-16-SLA.md.

### DEC-2026-32 | PROVISIONAL | JR-157–160 | SLA display and offline projection

Derive both views from a scoped authoritative SLA assignment. Only the lead view includes rationale. Keep explicit UTC instants, the policy IANA zone and the server observation time. Use a strict local offline projection and defer the full PatchIt envelope to Phase 10. Product and privacy owners must approve the display and handoff.

### DEC-2026-33 | PROVISIONAL | JR-161–JR-165 | Report preview scope

Specified the provisional report outline and typed snapshot boundary. Use JudgeIt branding and fixed sections for methodology, executive summary, scope, limitations and findings. A JudgeIt report author supplies bounded section copy and explicit redacted finding copy. The snapshot adapter supplies finalized, scoped findings, CVSS severity, structured reference IDs and immutable internal source keys from one consistent revision. Require the existing scoped lead permission, reject mixed scope and stale approved copy, and omit ineligible findings. The acceptance fixtures exercise a finalized finding plus draft, withdrawn, foreign-scope and stale cases. The owner still needs to approve branding, sections, allowed disclosure and external access.

### DEC-2026-34 | PROVISIONAL | JR-166–JR-170 | Text-only HTML preview

Specified a bounded UTF-8 HTML preview as the provisional renderer. Treat author copy as plain text, render a fixed table with up to 50 rows and 10 reference identifiers per row, and keep images and attachment bytes outside the preview. Use only explicit redacted copy selected for the precise finding revision. Preserve the exact source keys in the internal model and omit them from HTML alongside URLs, raw evidence and private notes. The positive fixture checks the expected title, severity and references. Negative fixtures cover markup-like and oversized text, unsupported characters, excess rows, and absent attachment bytes. Branding/disclosure approval and PDF delivery remain separate gates.

### DEC-2026-35 | PROVISIONAL | JR-171–JR-175 | Reviewer and exact report revision

Use the existing scoped Lead Auditor approval permission for the internal prototype. Bind immutable approval to one saved snapshot and one report revision with the authenticated reviewer and application UTC clock. Keep the prototype out of HTTP and persistent storage pending trusted snapshot, CSRF, disclosure, retention and role policy approval.

### DEC-2026-36 | PROVISIONAL | JR-176–JR-180 | Bounded PDF delivery

Use PDFBox 3.0.8 with built-in Courier, bounded lines/pages/bytes and fixed metadata. Generate and commit one byte artifact with the exact approved revision, checksum and timestamp. The isolated download adapter emits attachment headers and accepts scoped leads only. Review production role/transport policy, an embedded Unicode font and accessible layout before public delivery.

### 2026-11-27 | Session 19 provisional producer contract

Keep JudgeIt’s UTC generation timestamp in its own bounded, versioned envelope. Use an explicit replaceable projection for the existing strict PatchIt /0 prototype instead of relaxing its parser or representing a synthetic success as approval. Open schema, issuer binding, disclosure, scoring, authorization and retention decisions remain with both application owners.

### DEC-2026-37 | PROVISIONAL | JR-192–JR-195 | Native CVSS and SLA handoff

Use a separate JudgeIt-owned /1 format to preserve the original 4.0 assessment, separate priority, release-curated text and exact deadline context. Keep the /0 preview fixture isolated. Accept typed UTC instants with up to nine fractional digits and require a named policy zone. Product and privacy owners still approve disclosure, policy semantics and release; PatchIt owners still approve compatible consumption.

### DEC-2026-38 | PROVISIONAL | JR-197–JR-200 | Scoped finalized export audit

Use the existing scoped lead authority and a trusted revisioned snapshot port. Release only after every selected finding has passed scope, revision, state, provenance and metadata checks. A process-local bounded artifact and audit record commit together. Repeated downloads return the same receipt and bytes. Production requires an owner-approved durable adapter, authoritative identity and release checks.

### Session 21 import boundary

Reuse the existing 2,000,000-byte parser limit at the import intake. Keep the generic mutation limit for its existing clients. Keep the route unregistered until trusted target resolution, ingress read deadlines and deployment budgets receive security review. Legacy scope and provenance stay unchanged.

### Session 21 authorization coverage

Exercise existing server policy, the isolated HTTP mutation harness and an isolated persistence adapter. Keep bootstrap routes closed while product/security approval of actual session and membership authority is pending. The in-process limit protects a single gate instance. A production limit must have an approved scope and backend.

### Session 22 synthetic recovery

Use a network-isolated disposable PostgreSQL server and a fresh restore target with exact fixture verification. Operations and Privacy own live recovery and retention. The report snapshot in this drill is fixture-only.

### Session 22 responsive client

Use the existing design and real components. Test reflow and keyboard navigation with synthetic client state. Require an authorized end-to-end workflow and independent accessibility screening before release.

### Session 23 offline fixture verification

Use an explicitly synthetic, full-shape legacy PLogIt fixture and preserve the production parser and imports unchanged. Use the current native JudgeIt schema to test CVSS 4.0 and exact SLA data. Verify legacy CVSS 3.1 compatibility against the pinned downstream parser and service with PatchIt's existing in-memory journal fixture. Keep the two versions independent and require approved issuer/engagement binding, consented fixtures and contract decisions before opening production routes. Record unknown-version and replay behavior as local coverage only.

### Session 24 CI and release evidence

Use a CI-only Phase 12 workflow and an offline versioned handoff check. CI exercises disposable PostgreSQL, the bootstrap backend and synthetic contracts. The checker reports missing evidence and always exits nonzero so it cannot be used as deployment authorization. A runner failure, absent exact-commit scan, unverified producer/consumer evidence, or missing independent approval leaves release blocked. Operations and Privacy own staging, secrets, recovery and retention decisions. The approved runtime frontend package, protected integrations and production authorization remain open. See [release handoff](../operations/release-handoff.md).
