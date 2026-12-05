# External-application assumptions for JudgeIt

**Owner directive, 2026-11-06:** Other RES applications are not prerequisites for JudgeIt-local development. For unresolved external contracts, use small JudgeIt-owned adapters and synthetic fixtures, label assumptions, and reconcile with actual producer/consumer artifacts when the user merges applications. Never set a step to BLOCKED solely because another RES application has not been built.

This policy does not waive internal tests, authorize production, or permit live network calls, shared databases or changes to the other repositories. If a local acceptance test has not run, retain IN REVIEW rather than claiming DONE.

## PLogIt to JudgeIt: provisional inbound adapter

**Verified from mirrored PLogIt research:** The current legacy JSON export is unversioned and includes engagement metadata and selected `logs`. Existing log fields include `id` (UUID string), `reviewState`, and `attachmentFilenames`. APPROVED logs, optionally previously EXPORTED logs, are selected; other states are excluded. File bytes, attachment hashes, schemaVersion and a full evidence manifest are not currently promised.

**Local adapter assumption:** A future JudgeIt-owned parser reads the actual legacy export and selects `id`, `reviewState` and the raw serialized bytes of each included log. A trusted JudgeIt request context supplies organization/client/engagement grants and a source issuer namespace; that namespace is **not** a field in PLogIt JSON. `OfflineAppHandoff.stagePLogItLog` enforces role and scope, accepts APPROVED/EXPORTED only, retains the original UUID in a namespaced `SourceReference`, and returns an in-memory immutable byte snapshot. It does **not** parse, validate, save or import a real JSON file. The eventual parser must validate that the supplied UUID and state actually match the raw JSON, and enforce size limits.

When the real producer fixture is available, test nulls, enums, multi-log/empty exports, preservation of source UUID, duplicates and missing attachment content. Do not add imaginary producer fields.

## JudgeIt to PatchIt: provisional outbound adapter

**Known product ownership:** JudgeIt owns curated findings and future `remediation-tasks.json` exports; PatchIt owns remediation tickets and long-lived assets. The field-level PatchIt JSON interface remains unspecified.

**Local adapter assumption:** A future JudgeIt exporter first renders producer-owned remediation JSON. `OfflineAppHandoff.stagePatchItExport` checks lead-auditor authorization and correct tenant/client/engagement context, validates only that the payload is nonempty, and returns a defensive copy for a manual offline transfer. It does not render a schema, write a file, create a ticket, or prove that PatchIt accepts the bytes. Do not invent any PatchIt input fields. Define a producer-consumer contract and real fixtures at later integration.

## GaugeIt and transport isolation

GaugeIt receives posture metrics from PatchIt, not JudgeIt. JudgeIt does not create a direct GaugeIt edge, reach into foreign databases, invoke PLogIt REST at runtime, or accept backward status synchronization. Keep each app's data and credentials separate.

## Tests and merge gates

`sh scripts/test-session-01.sh` with JDK 21 compiles and runs existing domain-policy assertions plus 16 new synthetic adapter assertions for source IDs, local namespace, immutability, selected states, role/tenant denial and outbound permission. It requires no other application. `javac -Xlint:all --release 21` is also checked. All tests are domain-level, not a real cross-application integration test.

**Later integration gates:** Real PLogIt JSON schema/fixtures and parser, PatchIt versioned producer-consumer contract, actual JudgeIt database persistence and per-tenant authorization, HTTP/CSRF security, audit, idempotency, attachment absence notices, privacy/retention decisions, and Compose runtime checks. No production deployment is authorized.

**Rollback:** Remove `OfflineAppHandoff.java`, `OfflineAppHandoffTest.java` and their test-script references. No migrations or customer data are involved.
