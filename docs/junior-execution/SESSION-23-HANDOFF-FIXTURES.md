# Session 23 offline handoff evidence

Phase 12 is stacked on Phase 11 commit `5ab49e54ec302b74d6ca3cf55d5e9383ec566e80` while [PR #11](https://github.com/Edison3060/JudgeIt/pull/11) awaits acceptance. The original Phase 12 release gate requires actual producer and consumer acceptance, security and deployment evidence.

## JR-221

Reviewed PLogIt main tree `0fce5181a2265af5b37a8621d0156eb2eace21f8`. `ExportService` selects approved logs and optionally previously exported logs, counts all engagement logs and records export transitions. `JsonReportStrategy` emits an unversioned JSON object with filenames only. `ExportIntegrationTest` covers the leader JSON response and export transition, and uses CSV to check state selection. It publishes no trusted sanitized JSON fixture in the checked tree. JudgeIt has `LegacyPLogItParser`, the import journal and isolated authorization and evidence tests. Local persistence proof uses Flyway V1–V3, where V2 and V3 are test migrations. PLogIt and JudgeIt owners must supply and approve an export from a disposable authorized engagement and the trusted issuer/engagement binding. Privacy must approve the fixture and media disclosure. Operations owns the Phase 11 and release gates.

## JR-222

The first supported input is the unversioned PLogIt export described by `contracts/plogit-legacy-v0.schema.json`. Only `APPROVED` and `EXPORTED` records are present. The difference between the producer count and selected count represents records of unknown omitted state. Filenames carry no media bytes or authenticated content digests. JudgeIt preserves source UUIDs, hashes the received file locally and relies on server-resolved tenant, client, engagement and issuer. A local digest identifies the bytes received. Authenticity requires separate trusted producer evidence. The new fixture copies the serializer's full public field shape and uses exclusively synthetic values. It is not producer-emitted. Versioned envelopes, invalid counts and duplicate IDs fail the provisional contract. Tenant, issuer and privacy approval remain open.

## JR-223

Added a dependency-light offline acceptance harness to run the source-shaped fixture against the existing Draft 2020-12 schema and typed offline parser. No new service, migration, route, runtime dependency or trust binding was needed. JudgeIt owns the fixture and harness. Rollback is a revert of the fixture and test checkpoints and needs no database operation.

## JR-224

`python3 scripts/test-session-23-handoffs.py` passed one case locally. It observed two selected logs from four, two omitted logs of unknown state, original UUIDs and states, unchanged file and per-log SHA-256, a retained filename and the missing-attachment flag. The parser-only harness does not exercise a live API or database. The previously verified Phase 11 isolated journal and browser suites exercise separate synthetic samples. Actual exporter bytes and protected receipt-to-browser verification remain pending.

## JR-225

The local suite passed three tests. It rejected a future envelope, inconsistent count, duplicate UUID, draft state and unverified media digest with the exact existing parser errors. A content change under the same UUID changed the file and affected log digests and left the second log unchanged. Staging the original again returned identical results and did not write files or mutate a database. Phase 11 already runs distinct synthetic journal cases for replay, competing imports, foreign scope and immutable source rows. Those journal cases were not rerun locally for this fixture. No signature or source authenticity is inferred from a digest comparison.

## JR-226

Reviewed JudgeIt finalized export components and native and compatibility schemas at the stacked Phase 11 base. Reviewed PatchIt Phase 11 at `cb38b859c868c33cc3d3680e45acac42237ce244`, including `TaskParser`, `TaskImportService`, `ImportBatchRepository`, PostgreSQL V4 journal and service and database tests. PatchIt uses strict receiver envelopes and CVSS 3.1 base vectors. Its internal import is disabled by default and journals candidates pending asset review. JudgeIt exports native CVSS 4.0 and higher-fidelity SLA data. The two owners must sign a compatible schema and bind tenant, issuer, asset references and SLA authority. Privacy must approve disclosure. Real finalized production-shaped data and authorized staged persistence remain outstanding.

## JR-227

Use the existing native `judgeit-remediation/1` schema for the CVSS 4.0 and exact SLA metadata fixture. Keep the existing explicit `judgeit-remediation/0` to `patchit-judgeit/0` projection for synthetic receiver proof only. The compatibility fixture includes a specific CVSS 3.1 vector, two asset references for one finding, the same source-log UUID as the inbound fixture and a non-null UTC due date. The JudgeIt envelope keeps `generatedAt`. PatchIt's /0 input omits it and does not carry native SLA authority fields. Repeated identical imports must reuse the original journal receipt. Unsupported or unknown versions must never reserve an import slot. Keep scope, schema, privacy and ticket acceptance open pending the signed contract.

## JR-228

Added a read-only sibling-source harness. It takes a PatchIt source directory, projects the compatibility fixture using JudgeIt's existing adapter and builds PatchIt's actual parser and service with PatchIt's existing test annotations and in-memory journal. It writes generated material only to temporary files. No sibling repo files are changed, and no database or route is activated. Reverting the standalone tests removes the slice. Ran the local Python script, five tests passed. The first Java attempts found no scratch temp directory and no standalone `javac` launcher. Reran with a scratch working directory and the installed Java 21.0.13.1 compiler module, then observed a successful exit.

## JR-229

`python3 scripts/test-session-23-handoffs.py` validated the native fixture and the legacy projection. The native fixture kept CVSS 4.0, priority supplied by the fixture contract, policy `sla/7`, timezone `Asia/Bangkok` and the exact nanosecond deadline. `sh scripts/test-session-23-patchit.sh <pinned-source>` printed `PATCHIT_SYNTHETIC_CANDIDATES=2 UUIDS_VECTOR_DEADLINE_PRESERVED`. The actual PatchIt parser preserved the finding and source UUIDs, both asset references, the 3.1 vector and the UTC SLA date. The actual service returned `PENDING_ASSET_REVIEW` and made one payload write and two candidate writes to the in-memory journal. Neither result asserts that PatchIt accepts the native /1 fixture or that these rows are durable tickets.

## JR-230

The same projected bytes reused the first PatchIt batch ID and kept the candidate count at two. An unknown schema failed with `Unsupported import contract`. The original JudgeIt native /1 file failed with `Unexpected JSON object shape`. The service made no new reservation or write for the two rejections. Final in-memory counts were one batch, two reservation calls (one create and one replay), one payload write and two candidate writes. The test printed `PATCHIT_REPLAY_REUSED_BATCH UNKNOWN_AND_NATIVE_REJECTED_NO_NEW_WRITES`. The initial harness rerun exposed a malformed shell continuation on the native fixture argument, which was corrected before both checks passed. PatchIt production JDBC, returned HTTP responses and tickets were outside the test.

## Session regression and handoff

- `python3 scripts/test-session-23-handoffs.py` passed five tests on Python 3.12.14 and jsonschema 4.26.0.
- `sh scripts/test-session-23-patchit.sh <pinned-source>` passed with Java 21.0.13.1 against the exact sibling source and its in-memory journal. The local temp directory and compiler launcher were supplied from scratch.
- `sh scripts/test-session-02.sh` passed all 14 tests and the schema and fixture checks after adding the existing `fixtures/decisions-proposed.json` to the local materialization. The initial attempt had eight missing-file errors from that incomplete checkout.
- `python3 scripts/test-session-19-remediation.py` passed six tests, and `python3 scripts/test-session-20-remediation.py` passed three.
- The last Phase 11 full regression is [run 46214361196](https://github.com/Edison3060/JudgeIt/actions/runs/46214361196). Existing workflow triggers do not include a push to Phase 12 or PRs targeting Phase 11. Phase 12 full CI and release verification are Session 24 tasks. Maven, PostgreSQL, live producer output and protected HTTP and UI integration were not exercised in this session.

[PR #12](https://github.com/Edison3060/JudgeIt/pull/12) is draft and stacked on draft PR #11. No runtime code, workflow, migration, producer or consumer contract changed. Phase 11 sign-off, privacy and authorized fixture review, signed version alignment, trusted scope, durable authorized staging, independent accessibility/security, operations and release verification remain open. **READY WITH PROVISIONAL INTEGRATION** for JR-231–JR-240 after the controller update.
