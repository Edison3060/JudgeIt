# Session 12 validation

Executable `3dabbb463045e7804e6f8a926555613a3e9d1dc6` passed [push CI](https://github.com/Edison3060/JudgeIt/actions/runs/45313999720) and [draft PR CI](https://github.com/Edison3060/JudgeIt/actions/runs/45314006042). The PR checked out merge-test commit `25375debddccbe16e077bf407e0636bf6674dbc1`, whose tree matched the executable push. Both runs passed 60 JUnit tests, zero failures, errors or skips, including all eight FindingAuthoringPersistenceTest cases, and 16 Vitest tests. The intermediate JR-120 push and PR checks [45313901381](https://github.com/Edison3060/JudgeIt/actions/runs/45313901381) and [45313906324](https://github.com/Edison3060/JudgeIt/actions/runs/45313906324) also passed. PR #6 remains draft and based on Phase 05 `f605e2316585282a2e5e8e6956f856163633d629`.

## Commands and scope

- CI executed `mvn -B -ntp -f backend/pom.xml verify` on Java Temurin 21.0.13 and Maven 3.10.1 with isolated PostgreSQL 16.16. The authoring tests imported `fixtures/plogit-multilog.json` and asserted state, audit, revisions, identities and row counts. V7 and V8 applied once with zero migrations on rerun.
- `sh scripts/test-session-01.sh`, `sh scripts/test-session-02.sh` (14 tests), `python3 scripts/test-session-04-fixtures.py` (5 tests), `npm --prefix frontend test`, `npm --prefix frontend run build`, and `sh scripts/test-session-09-browser.sh` (Chrome 157.0.8103.78) succeeded in CI. Both Python checks, Vitest and the TypeScript/Vite build also exited 0 locally.
- Reviewed the changed paths against the baseline. The session only adds code for the isolated services and test-only V7/V8. Private HTTP and production migration activation remain pending.

| Step | Status | Checkpoint | Observed or verified |
|---|---|---|---|
| JR-111 | DONE | [`ff4f08d8`](https://github.com/Edison3060/JudgeIt/commit/ff4f08d8e2c883aea2d1a41fe06b63a05e46e6bc) | Verified actual V6, draft revision, security and open decision prerequisites against the prior phase SHA and CI. |
| JR-112 | IN REVIEW | [`e988a998`](https://github.com/Edison3060/JudgeIt/commit/e988a99840ffeb1ee3c00ed9e7c1dd0304e38c97) | Typed transition matrix and positive and rejection fixtures recorded under DEC-2026-23. Owner policy remains open. |
| JR-113 | IN REVIEW | [`9fde7e49`](https://github.com/Edison3060/JudgeIt/commit/9fde7e492c9f42d71cffb4bfa93ea9eba91482da) | V7 applies once and validates on rerun. Submit/finalize state and audit writes execute against isolated PostgreSQL. |
| JR-114 | IN REVIEW | [`6cc74547`](https://github.com/Edison3060/JudgeIt/commit/6cc745476170acef155ba41c0e10aaee9a98baa9) | Independent finalization records the submitter and lead in order, increments the revision from 1 to 3 and preserves text and original source data. |
| JR-115 | IN REVIEW | [`cd087f9e`](https://github.com/Edison3060/JudgeIt/commit/cd087f9edd232b588eb6d745c3c555358ccb5e59) | Skipped review, wrong issuer, stale revisions, self-approval, unauthorized approval, terminal changes and late edits rejected with unchanged source and expected audit counts. |
| JR-116 | DONE | [`9334e231`](https://github.com/Edison3060/JudgeIt/commit/9334e231584adddc507c451cc1859bcdc97a41b2) | Verified V2 many-to-many provenance, exact authoring scope and missing approved canonical IDs and cross-engagement grants. |
| JR-117 | IN REVIEW | [`05cc8e6e`](https://github.com/Edison3060/JudgeIt/commit/05cc8e6e0b66a402b332d3a6bdaa24af453f5b35) | Typed asset and weakness key and acceptance fixtures documented under DEC-2026-24. Owner identity and visibility policy remains open. |
| JR-118 | IN REVIEW | [`70b3d059`](https://github.com/Edison3060/JudgeIt/commit/70b3d059461c9d9df1019c5732247329d742f76d) | V8 applies once and validates on rerun. Unique group binding and link insertion roll back together on conflicts. |
| JR-119 | IN REVIEW | [`27915c78`](https://github.com/Edison3060/JudgeIt/commit/27915c78f989209d74a2da502f2319b7815f12fb) | Two matching observations resolve to the existing finding at revision 2 with two original source UUIDs and unchanged imported snapshots. |
| JR-120 | IN REVIEW | [`3dabbb46`](https://github.com/Edison3060/JudgeIt/commit/3dabbb463045e7804e6f8a926555613a3e9d1dc6) | Foreign scope, unrelated weakness or asset, duplicate link, conflicting grouping, missing associations and post-submission writes rejected. The older association path cannot change an authored finding. |

## Phase and next assignment

READY WITH PROVISIONAL INTEGRATION. Session 13 is JR-121–JR-130 on the proposed Phase 07 branch stacked on the unmerged Phase 06 branch. No Phase 07 implementation is part of this checkpoint. Phase 06 acceptance remains open for lifecycle, role and independent reviewer policy, group classification and cross-engagement visibility, real issuer and tenant mapping and re-export, authenticated HTTP/CSRF, privacy, audit and evidence retention, security scans and production schema/backup. INT-001 remains provisional. PatchIt acceptance remains later work.
