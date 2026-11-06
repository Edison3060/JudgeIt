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
