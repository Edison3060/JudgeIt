# JudgeIt senior guardrails and debugging decisions

**Product:** JudgeIt is the auditor's judgement layer. It may classify vulnerabilities, author findings, assign reviewed scores and SLAs, and report/export. It does not patch assets, modify PLogIt logs or read another app database. Offline JSON transfers are the baseline.

**Before code:** Sign off tenant/auth/role model, finding-to-source cardinality, legacy PLogIt reader, media absence handling, CVSS v4.0 representation, SLA calendar, asset references and producer-owned remediation export. Proposed source paths are not evidence of code.

| Symptom | Inspect owner | Required response |
|---|---|---|
| Legacy PLogIt JSON rejected because schemaVersion absent | LegacyPLogItParser | Accept explicitly supported legacy format; reject unknown future versions |
| Auditor sees image filename but no image | SourceEvidence + import report | Disclose absent bytes/hash, do not invent attachment retrieval |
| Duplicate import creates duplicate findings | ImportService journal | Namespace by tenant+source identity, repeat-import test |
| Evidence mutated during review | SourceEvidence vs FindingService | Keep immutable source; store judgment in distinct finding |
| Score differs from FIRST calculator | CvssValidator/Calculator | Test official vectors/version before adjusting formula |
| SLA due date changes across clients | SlaService | Server-owned clock/timezone and versioned policy |
| Cross-tenant evidence displayed | TenantGuard and repository filters | Authorize in backend, test BOLA/IDOR with two tenants |
| Report includes rejected finding | ReportApprovalService | Finalized-only query and versioned report snapshot |
| PatchIt rejects remediation JSON | RemediationExportService + schema | Producer-consumer fixture and version agreement |
| CI green but deployment unavailable | Build/deploy log | Keep deployed/live-verified BLOCKED until actual health/TLS proof |

## Hard rules

- No untrusted uploaded filename/Markdown/JSON path becomes filesystem path or executable HTML.
- No client-supplied tenantId, finding score, approval or dueAt may override server policy without permission checks.
- Preserve source UUID and evidence provenance, version export schema, audit sensitive actions and isolate tenant data.
- Keep original workspace process logs, and no source comments under standing workspace style; config may have comments.
- Verification includes Maven/PostgreSQL integration, frontend lint/build/tests, real HTTP auth/CSRF, Semgrep, Trivy, browser accessibility, schema fixtures and rollback.

**Escalation:** `[BLOCKED JR-___] exact symptom; revision; expected approved spec; payload/test; observed state; owner service; security impact; smallest safe remedy; required decision; rollback`. Do not silently turn speculative choices into code.
