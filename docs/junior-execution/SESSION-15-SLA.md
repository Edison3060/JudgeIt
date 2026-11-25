# Session 15 SLA policy and deadline evidence

## JR-141 policy inventory

Phase 08 stacks on reviewed Phase 07 head `68cd58b4c6f343ad4cf2690d5ff0ce492a672f84`. Phase 07 [draft PR #7](https://github.com/Edison3060/JudgeIt/pull/7) remains open and its [last executable PR regression](https://github.com/Edison3060/JudgeIt/actions/runs/45532177569) passed. Phase 07 sign-off remains open.

The [app product specification](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/JudgeIt%20-%20Product%20Spec.md) presents example deadlines and leaves their rules for scoping. The suite handoff spec proposes a policy version and due timestamp. `fixtures/decisions-proposed.json` marks `slaCalendar` PROPOSED. No approval reference exists in the decision record read for this slice. `Finding.java` carries identity, status, revision and source UUIDs. `PriorityService` and disposable V11 preserve explicit business priority separately from CVSS. Neither owns a clock or an SLA policy. The requested production `SlaPolicy.java` lookup returned 404. `rg -n 'SLA|deadline' backend/src frontend/src` across the fetched Phase 07 source returned exit 1 with no matches. No existing SLA migration was found in the branch comparison.

The product owner owns event choice, priority mapping, time basis, timezone, holidays and exceptions. The security/privacy owners own live tenant scope, access and retention. Builder Lead reviewed the source inventory. Schema approval and the original Phase 07 acceptance gate are pending.

## JR-142 proposed policy contract

A disposable policy belongs to an organization, client and positive integer version. The version binds an effective instant, start event kind, explicit business priority, time basis, IANA timezone, whole-day duration and immutable holiday set. Each fixture version models one priority rule. There is no fallback between organization/client, versions, or priorities. Keep previous versions readable, reject duplicate writes and keep the model behind test sources. A real policy may group multiple rules under one version, subject to owner approval.

Positive case: version 1 for HIGH, FINALIZED, elapsed two days and America/New_York, effective 2026-01-01T00:00:00Z. Store and read back every field. A version 2 write must preserve version 1. Unknown version, wrong scope, duplicate version and invalid timezone must fail with stable codes and preserve the row count. No implicit priority comes from severity or a score.

Provisional migration V12 is confined to Flyway test resources and explicit isolated schemas. Dropping the disposable schema removes the experiment. Production policy and persistence remain blocked until the owner approves the event, rules, scope, timezone and exception semantics.

## JR-146 deadline service inventory

The Phase 07 production `SlaService.java` lookup returned 404. `FindingReviewService.transition` uses explicit status transitions and authorization. `FindingRepository` owns finding revisions and the scoped write. `PriorityService` stores a separate explained priority. Existing fixed-clock tests exercise finding and session behavior, and no clock attaches an SLA to the finding. The product owner owns the authoritative start event, calendar behavior and pause rules. Access, retention and report/export visibility remain under the unresolved security/privacy and product decisions.

## JR-147 proposed deadline contract

The pure calculator takes a resolved policy, a synthetic finalization event with finding UUID and instant, explicit priority, zero pause and an injected clock. The event lies between policy effectiveness and current time, inclusive. It returns the finding UUID, exact policy key, time basis, zone ID, start instant and due instant. Finding evidence and lifecycle are independent.

Elapsed days are 24 hours each. Business days count weekdays after the event date, excluding the configured holiday dates, and retain its local wall time. The Java SE 21 [LocalDateTime.atZone contract](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/time/LocalDateTime.html#atZone(java.time.ZoneId)) was checked on 2026-11-25. It resolves overlaps to the earlier offset and moves gaps forward by the gap length. The prototype rejects a weekday if this conversion moves its wall time to another date. Two elapsed days is a fixture duration. The product owner still needs to approve working-day schedules, zone/calendar versioning, DST decisions, timestamp provenance and exception authority.

No HTTP route, client override, transition hook, deadline database table or cross-app serialization is wired in this slice. Zero pause is the only valid prototype input. Missing or unapproved events never imply an automatic clock.

## JR-148–150 provisional executable evidence

- `SlaPolicyPersistenceTest` verified all version fields, migration repeatability, tenant-client version lookup and row counts in an isolated PostgreSQL database. Unknown version or scope and malformed timezone return stable failures. Two stored versions remain independent and the selected historical version supplies the exact deadline provenance.
- `SlaDeadlineTest` expected Friday 2026-03-06 09:00 in New York plus one business day to be Monday 09:00 after the DST shift, observed 2026-03-09T13:00:00Z. An elapsed 48-hour clock starting 2026-10-31T13:00:00Z produced 2026-11-02T13:00:00Z. A Bangkok Friday 09:00 start with a synthetic Monday holiday produced Tuesday 09:00, 2026-11-24T02:00:00Z.
- Events before policy effectiveness or after the fixed clock returned `INVALID_SLA_START_EVENT`. A priority mismatch returned `SLA_PRIORITY_NOT_MAPPED`. Null, negative and positive pause values returned `INVALID_SLA_PAUSE`. Arithmetic beyond `Instant.MAX` returned `SLA_DEADLINE_OUT_OF_RANGE`. The same valid input after rejections produced its original UTC due instant.
- Verified with `mvn -B -ntp -f judgeit/backend/pom.xml verify` plus the scratch Maven proxy/cache, Java temp directory and Mockito Java agent. The test harness used the CI disposable-schema flag and local PostgreSQL 16.9 with loopback-only connection. Java 21.0.5, Maven 3.9.12. Build exit 0, 83 tests run, 0 failed, 0 errors and 0 skipped. V12 applied exactly once and reran as a no-op for each of three policy cases.
- `sh scripts/test-session-01.sh` passed 53 policy/offline assertions. `sh scripts/test-session-02.sh` passed 14 Python tests and schema validations. `python3 scripts/test-session-04-fixtures.py` passed 5 tests. `npm --prefix frontend test` passed 16 and `npm --prefix frontend run build` passed TypeScript and Vite.
- Setup notes: the PostgreSQL Unix socket was unavailable in the sandbox. A loopback-only fixture server worked. Initial Maven DNS and stale proxy failures were resolved by creating proxy settings in the same executor invocation. The local Chromium launcher initially had no installed binary.
