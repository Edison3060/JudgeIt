# Session 08 validation and phase gate

Session 08 assessed JR-071 through JR-080 on `work/judgeit-phase-04`. Baseline `dcd5a9f781bf53dc05a3628f6fc9fec00e629ed6`. The phase continues to target `work/judgeit-phase-03` in draft PR #4. Reviewer was the Builder Lead.

| Junior Step | Status | Pushed commit | Successful push check |
|---|---|---|---|
| JR-071 | DONE | `e27b24a96eb5466376822c1e9fcad6b66cc523cf` | [44996121005](https://github.com/Edison3060/JudgeIt/actions/runs/44996121005) |
| JR-072 | IN REVIEW | `5ea160450514cb1563cd099b77600b2b5e3c3cb9` | [44996153919](https://github.com/Edison3060/JudgeIt/actions/runs/44996153919) |
| JR-073 | IN REVIEW | `53d1c6b993353e0cc4e5790ea305028b37535e98` | [44996187553](https://github.com/Edison3060/JudgeIt/actions/runs/44996187553) |
| JR-074 | IN REVIEW | `37db95f22036933f19bade6f5a627a57398ea085` | [44996248620](https://github.com/Edison3060/JudgeIt/actions/runs/44996248620) |
| JR-075 | IN REVIEW | `47e452e6ec917a0eaa3d8f3e1a0227e2027faa77` | [44996287449](https://github.com/Edison3060/JudgeIt/actions/runs/44996287449) |
| JR-076 | DONE | `fdf2d73472db2fef3c0d33f44f5b3aa07a4bf822` | [44996309088](https://github.com/Edison3060/JudgeIt/actions/runs/44996309088) |
| JR-077 | IN REVIEW | `8479a032ce4baec147c91f6027eb7ecd6c014e44` | [44996367303](https://github.com/Edison3060/JudgeIt/actions/runs/44996367303) |
| JR-078 | IN REVIEW | `24abbae565b544c62330290312d176ba1f4cfa9e` | [44996499384](https://github.com/Edison3060/JudgeIt/actions/runs/44996499384) |
| JR-079 | IN REVIEW | `59416bb9530a89d197526d5204a9f25edf1937e0` | [44996556481](https://github.com/Edison3060/JudgeIt/actions/runs/44996556481) |
| JR-080 | IN REVIEW | `6f50d898d35fb5b89312200381d1b121d01a06c9` | [44996606222](https://github.com/Edison3060/JudgeIt/actions/runs/44996606222) |

## Observed results

Final executable `6f50d898d35fb5b89312200381d1b121d01a06c9`. Both [push CI](https://github.com/Edison3060/JudgeIt/actions/runs/44996606222) and [PR CI](https://github.com/Edison3060/JudgeIt/actions/runs/44996610973) succeeded on November 22, 2026.

| Command | Environment and outcome |
|---|---|
| `mvn -B -ntp -f backend/pom.xml verify` | Java 21.0.13, Maven 3.10.1, disposable PostgreSQL 16.16. 45 JUnit passed with zero failures, errors or skips. All five new `ImportUploadTest` methods passed. |
| `npm --prefix frontend test` | Node 22, Vitest 3.2.4 and jsdom. 12 tests passed including three new `Imports.test.tsx` methods. |
| `npm --prefix frontend run build` | TypeScript check and Vite 6.4.6 build passed. |
| `sh scripts/test-session-01.sh`, `sh scripts/test-session-02.sh`, `python3 scripts/test-session-04-fixtures.py` | Prior policy, offline JSON and OpenAPI checks passed in CI. Local Python unittest discovery (14) and fixture checks (5) passed independently. The local shell policy test required a workspace TMPDIR and then exited 127 because javac was unavailable. |
| `git diff HEAD~10 --check` | Passed on the 10 JR commits before this reconciliation. Local baseline matched all 173 GitHub blob SHAs. |

- `plogit-multilog.json`: an authorized synthetic actor imported two original UUIDs into one batch for producer engagement 42, with zero reused, two omitted and one missing-media reference. Same-file replay preserved batch/UUIDs and recorded a second actor/timestamp event with zero new and two reused.
- Rejected unsafe names, invalid tokens, wrong role and producer binding, oversize body, excess depth and trailing JSON. Negative assertions verified stable failures and zero persistence. A disposable audit constraint failure after journal writes rolled back the new batch, log, digest and links, preserving the previous committed attempt. Direct audit deletion was rejected.
- `session-08-receipt.json` and `session-08-invalid-receipt.json`: the jsdom trial showed exact counts, source UUIDs and actor/time on success. Invalid and failed responses cleared prior success and exposed no internal error details.
- Source-only producer check at `0fce5181a2265af5b37a8621d0156eb2eace21f8` confirmed the current [JSON formatter](https://github.com/Edison3060/PLogIt/blob/0fce5181a2265af5b37a8621d0156eb2eace21f8/backend/src/main/java/io/muzoo/ssc/plogit/service/export/JsonReportStrategy.java) and [export state transition](https://github.com/Edison3060/PLogIt/blob/0fce5181a2265af5b37a8621d0156eb2eace21f8/backend/src/main/java/io/muzoo/ssc/plogit/service/ExportService.java). Genuine exporter files are pending. Current producer basenames can include periods or start with an underscore. The provisional consumer permits fewer names and may require a safe local rename. A genuine re-export may change `reviewState` from APPROVED to EXPORTED and trigger the full-record digest conflict rule. Review that policy with authentic artifacts before phase acceptance.

## Phase 04 release hold

Owner DEC-2026-04/06 and provisional DEC-2026-15/16 remain open for issuer mapping, actor visibility, tenant/auth/CSRF, privacy and retention. Genuine producer outputs, authenticated HTTP, real browser accessibility, release scans, and production schema/backup review remain outstanding. V4 is test-only and the receipt UI is exercised through a test handler. Keep draft PR #4 unmerged.

**READY WITH PROVISIONAL INTEGRATION** for independent Session 09 evidence-read work in isolated tests. Use stacked ancestry from phase 04. There is no Session 09 work in these changes.
