# Session 02: source baseline and prerequisite inventory (JR-011 / JR-016)

## Verified source
- JudgeIt phase branch `work/judgeit-phase-01` at initial head `2baf3990e3d2e269ef29a4454c538e982e112c0e`. Session 01 completed six narrowly scoped JRs; JR-004/005/009/010 remain IN REVIEW because HTTP, database and client acceptance have not run.
- Canonical `Edison3060/PLogIt` `backend/src/main/java/io/muzoo/ssc/plogit/service/export/JsonReportStrategy.java` and `backend/src/main/java/io/muzoo/ssc/plogit/service/ExportService.java` inspected on 2026-11-06. Research snapshot was `28aa1561cb59637e954a08caf2a2ed068178a9fb`. The currently inspected source emits unversioned JSON with engagement metadata and a `logs` array. Each log has `id` (UUID string), `reviewState`, `attachmentFilenames`, timestamps and author/result fields. The exporter selects APPROVED and optional EXPORTED only, and is a leader-only POST that changes approval state and emits audit events. No attachment bytes/hashes, export ID, producer `schemaVersion` or manifest.
- Source file `planning/RES-application-plan/Suite - Handoff Contracts and Evidence.md` is research DRAFT, not signed producer agreement. The original Phase 01 gate requires owner-approved product boundaries and real producer verification.
- Actual JudgeIt branch: only Java21 policy classes and synthetic JDK tests, no Spring Boot server, PostgreSQL migrations, frontend or GitHub CI. Existing offline adapter `OfflineAppHandoff` stages preselected source bytes but does not parse export files.
- Historical filename `evidence-pack.json` is conceptual; producer outputs `*-evidence.json`. `totalLogCount` counts source logs in the engagement, not the number selected in the export.

## Prerequisites and ownership
- Producer behavior and structural fields: PLogIt source owner. Any producer change needs separate approval and a real export fixture.
- Import context/issuer namespace, client and organization grants: JudgeIt server owner; currently synthetic/proposed and not present in producer export.
- Source evidence privacy, classification, retention, attachment handling, cardinality and customer namespace: product/security/privacy owner. See DEC-2026-04 and SESSION-02-DECISION-CONTRACT.md when added.
- Consumer validation and replaceable staging: JudgeIt local tooling. First safe slice: no customer data or persistence, fail closed, preserve source UUID and raw content boundaries.
- Later checks: real producer empty/multi/nullable exports, authorized HTTP/CSRF, import audit/idempotency/storage, actual PatchIt consumer tests and CI; cannot be called passed from synthetic data.

## Architecture and risk
Offline manual PLogIt JSON -> JudgeIt-owned local validator/immutable staged evidence -> future auditor-created findings -> reviewed JudgeIt remediation JSON -> manual PatchIt import. No cross-app database, REST or backward webhook. Imported log evidence does not become an auditor finding automatically. No production processing authorized.
