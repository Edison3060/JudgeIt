# Session 10 validation

Exact executable: `76e47d2eab95ad62f64a29ff10de70c36258ccb5`. Branch `work/judgeit-phase-05` and [draft PR #5](https://github.com/Edison3060/JudgeIt/pull/5), stacked on Phase 04. Both [push 45190623490](https://github.com/Edison3060/JudgeIt/actions/runs/45190623490) and [PR 45190638048](https://github.com/Edison3060/JudgeIt/actions/runs/45190638048) completed successfully.

## Executed verification

- `mvn -B -ntp -f backend/pom.xml verify` in the disposable PostgreSQL 16 CI service. 52 JUnit tests passed on PostgreSQL 16.16 with zero failures, errors or skips. Both runs passed 16 Vitest tests, TypeScript/Vite, a headless Chrome evidence smoke test and earlier regressions. `EvidenceReviewPersistenceTest` covers filter, pagination, decision actor/date, reopen, unauthorized input, both association directions, exact scoping, duplicate links and unchanged imported evidence. Flyway applied V1–V5 and returned zero on a second migrate in that fixture.
- `npm --prefix frontend test` and `npm --prefix frontend run build` passed in GitHub Actions and locally. Vitest covered the isolated queue component. The existing `sh scripts/test-session-09-browser.sh` checks inert evidence detail in headless Chrome. Authenticated queue HTTP and browser integration are pending.
- `sh scripts/test-session-01.sh`, `sh scripts/test-session-02.sh` and `python3 scripts/test-session-04-fixtures.py` passed in CI. Locally, the Session 01 script first encountered an unavailable default temporary directory and then missing javac. Session 02 first hit incomplete snapshot dependencies and passed all 14 Python tests and three schema fixture checks after restoring the committed files. Session 04 passed five cases.
- CI tool versions were JDK 21.0.13, Maven 3.10.1, Vitest 3.2.4, Vite 6.4.6 and Chrome 157.0.8103.78. Four JUnit cases ran in `EvidenceReviewPersistenceTest` with zero failures, errors or skips.

## Individual checkpoints

| JR | Status | Checkpoint |
|---|---|---|
| JR-091 | DONE | [`dbfbad6`](https://github.com/Edison3060/JudgeIt/commit/dbfbad601f2f0aaad4aade65268fa06317a1fa92) |
| JR-092 | IN REVIEW | [`8089209`](https://github.com/Edison3060/JudgeIt/commit/80892093914976068eb57abdef8b8db310f34b6e) |
| JR-093 | IN REVIEW | [`e0be226`](https://github.com/Edison3060/JudgeIt/commit/e0be2263de49745a0647392fb693cfbe695e6996) |
| JR-094 | IN REVIEW | [`74b9c26`](https://github.com/Edison3060/JudgeIt/commit/74b9c26f7adf17fa6ebcd5ee32f861eff3ce3d2f) |
| JR-095 | IN REVIEW | [`5d613d4`](https://github.com/Edison3060/JudgeIt/commit/5d613d47e0e34b9d6907bc90113f3074eacf9a46) |
| JR-096 | DONE | [`5b3bc7b`](https://github.com/Edison3060/JudgeIt/commit/5b3bc7b3d39fa9a6c33c073d188980a066dff2e7) |
| JR-097 | IN REVIEW | [`182cb72`](https://github.com/Edison3060/JudgeIt/commit/182cb7272585d203b329cfdbdcf8fafb32c5c3d2) |
| JR-098 | IN REVIEW | [`dd199bc`](https://github.com/Edison3060/JudgeIt/commit/dd199bcd1cff2b8e4d44ff800973068aa63e12b1) |
| JR-099 | IN REVIEW | [`619062c`](https://github.com/Edison3060/JudgeIt/commit/619062c64d4b004641fc917f16f68531bf2d7702) |
| JR-100 | IN REVIEW | [`76e47d2`](https://github.com/Edison3060/JudgeIt/commit/76e47d2eab95ad62f64a29ff10de70c36258ccb5) |

## Phase gate

The immutable import is verified in disposable storage. Live issuer, tenant and reviewer policy, authentic PLogIt and re-export reconciliation, evidence privacy/retention, authenticated transport, release scans and production migration/backup approval remain open. V5 is test only. Roll back isolated work by removing the disconnected adapters and discarding the test schema. Retain the immutable import journal. Next safe increment is Session 11, JR-101–JR-110. Stack Phase 06 on Phase 05 while PR #5 remains draft.
