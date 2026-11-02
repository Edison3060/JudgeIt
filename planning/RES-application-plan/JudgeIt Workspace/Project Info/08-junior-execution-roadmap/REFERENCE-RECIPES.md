# JudgeIt junior reference recipes

Outlines only. No implementation or passing tests are implied.

## Isolated backend/frontend test gates (once source exists)

```sh
cd backend && mvn test
cd ../frontend && npm ci && npm run lint && npm run build && npm run test -- --run
```

Read actual package scripts and selected toolchain before running.

## Legacy import contract characterization

```text
Given: PLogIt actual unversioned exported JSON, with exportedAt, engagementId, logs and attachmentFilenames.
Validate the known fields and accepted nullability without inventing schemaVersion.
Verify sourceLogId preserved byte-for-byte as canonical UUID.
Store a distinct findingId for auditor decisions; do not mutate source evidence.
Import same file twice under same tenant/source namespace: one immutable source set, audited repeat.
Try malformed Markdown, huge nested logs, unknown file type and cross-tenant import: reject or safely sanitize.
Show "attachment filenames only; image bytes unavailable" in auditor review.
```

## CVSS and SLA unit fixture

```text
Use official FIRST CVSS v4.0 published example vector and expected score, not a guessed value.
Keep version+vector+Base/Threat/Environmental metrics with scoring provenance.
Inject a fake clock for SLA boundary and timezone tests.
Reject unknown metric or nonfinite score without mutating finding.
```

## Remediation export

```text
Finalize an authorized finding with source UUIDs, affected asset reference, versioned CVSS and SLA.
Export schemaVersion/exportId/findingId/sourceLogIds/assetRef/dueAt/policyVersion.
Validate JSON against producer-owned JSON Schema Draft 2020-12 and PatchIt consumer fixture.
Repeat export and import; never duplicate a ticket without a policy decision.
```
