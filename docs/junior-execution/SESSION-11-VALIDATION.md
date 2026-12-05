# Session 11 validation

Executable `87a8515f7f9df25e0521bf006cc1c9ff33fd6600` passed [push CI](https://github.com/Edison3060/JudgeIt/actions/runs/45310181701) and [draft PR CI](https://github.com/Edison3060/JudgeIt/actions/runs/45310188763). The PR merge test commit `0acdabc6ccc20c0474419fe3bff0d47a20831974` used the same tree as the executable push. Both runs passed 56 JUnit tests with zero failures, errors or skips, on isolated PostgreSQL 16.16, plus 16 Vitest tests, TypeScript/Vite, headless Chrome evidence smoke, and earlier policy and JSON fixture checks.

## Scope and commands

Phase 06 is based on Phase 05 `f605e2316585282a2e5e8e6956f856163633d629`, which was 174 commits ahead of main `ff2a1a5e067552953e66976c45af3dbfd2573667` and zero behind. [PR #6](https://github.com/Edison3060/JudgeIt/pull/6) is draft, stacked on Phase 05 PR #5. Builder Lead reviewed the patch and CI. The branch changes implement the Java authoring slice and V6 testing migration with no private HTTP routing.

CI ran `mvn -B -ntp -f backend/pom.xml verify` using JDK 21 and the PostgreSQL 16.16 service. FindingAuthoringPersistenceTest ran four synthetic storage and service tests using fixtures/plogit-multilog.json. V6 applies once over existing V2 fixture rows and is a no-op on a second migration. CI also ran `sh scripts/test-session-01.sh`, `sh scripts/test-session-02.sh`, `python3 scripts/test-session-04-fixtures.py`, `npm --prefix frontend test`, `npm --prefix frontend run build` and `sh scripts/test-session-09-browser.sh` using Chrome 157.0.8103.78.

Local Vitest (16), TypeScript/Vite, offline JSON/decision (14) and fixture checks (5) passed. The local Java policy script initially lacked a usable temp directory and then returned exit 127 because javac was unavailable. CI ran and passed the policy script. An initial npm install invoked from a nested path failed to find package.json and the corrected command succeeded.

## Reviewed history

- [45309950502](https://github.com/Edison3060/JudgeIt/actions/runs/45309950502) failed Maven compile at JR-108 because the first checkpoint omitted repository list and edit. The corrected checkpoint `62936026` passed [45309990063](https://github.com/Edison3060/JudgeIt/actions/runs/45309990063).
- [45310145268](https://github.com/Edison3060/JudgeIt/actions/runs/45310145268) and [45310150809](https://github.com/Edison3060/JudgeIt/actions/runs/45310150809) failed the initial JR-110 test because its assertion expected display text instead of the internal FORBIDDEN code. Corrected in the verified executable commit.

| Step | Status | Checkpoint | Observed |
|---|---|---|---|
| JR-101 | DONE | [`292adbb5`](https://github.com/Edison3060/JudgeIt/commit/292adbb5d6f2fc9659d2084303110b6b07646fd0) | Verified V2 identity and source provenance prerequisites. |
| JR-102 | IN REVIEW | [`2ecad9a9`](https://github.com/Edison3060/JudgeIt/commit/2ecad9a9f36ba69a4b2080c6aeb943d88fabd0d2) | Provisional draft, replay and evidence contract documented. Owner approval open. |
| JR-103 | IN REVIEW | [`04271aa0`](https://github.com/Edison3060/JudgeIt/commit/04271aa0e8f506dd0a5471ab8a42b7f1284b99d0) | Disposable V6 atomic insert and source link passed PostgreSQL. |
| JR-104 | IN REVIEW | [`58bf46e4`](https://github.com/Edison3060/JudgeIt/commit/58bf46e4a526aea5dbabf227ed5a62107b40fcbe) | Stable server finding UUID and immutable original source round-tripped in PostgreSQL. |
| JR-105 | IN REVIEW | [`90cdfcf7`](https://github.com/Edison3060/JudgeIt/commit/90cdfcf73b4eb3dc9aa385ed046b3fc639e00bbb) | Concurrent replay left one finding and one original source link in PostgreSQL. |
| JR-106 | DONE | [`e7cebcf6`](https://github.com/Edison3060/JudgeIt/commit/e7cebcf682f735af32645297e5ae5031dd2b3d33) | Verified role, grant, error and HTTP authoring prerequisites. |
| JR-107 | IN REVIEW | [`7e6fda2c`](https://github.com/Edison3060/JudgeIt/commit/7e6fda2c12f6f16e359ea4fe7f5595c05c3b97b3) | Provisional exact-scope access and compare-and-set contract documented. Owner approval open. |
| JR-108 | IN REVIEW | [`62936026`](https://github.com/Edison3060/JudgeIt/commit/629360263c0a2337b7dd390c13929f0812e5d1f8) | Guarded create, read, list and optimistic edit passed PostgreSQL. |
| JR-109 | IN REVIEW | [`e0949170`](https://github.com/Edison3060/JudgeIt/commit/e0949170e4031380650c7feeb5cc5e7cbe7dc123) | Auditor edit, lead read and UUID paging passed with unchanged source. |
| JR-110 | IN REVIEW | [`87a8515f`](https://github.com/Edison3060/JudgeIt/commit/87a8515f7f9df25e0521bf006cc1c9ff33fd6600) | Forbidden access, wrong scope, duplicate request and stale write rejected in PostgreSQL. |

## Gates and next assignment

READY WITH PROVISIONAL INTEGRATION. Session 12 can continue Phase 06 with JR-111–JR-120. Session 11 only establishes the isolated draft behavior. Open gates include owner approval for draft read/write roles, tenant and issuer binding, replay and data retention, real PLogIt exports and re-export compatibility, authenticated HTTP and CSRF, release scans and production schema and backup approval. Existing association policy and any cross-engagement linking still need owner reconciliation. INT-001 stays PROVISIONAL.
