# Session 09 validation and readiness

Verified 2026-11-23 by the Builder Lead. Phase 05 is stacked on Phase 04 at `70e5873d4a62dddf9cb476b760fbfea650cdfc5f`. [Draft PR #5](https://github.com/Edison3060/JudgeIt/pull/5) stays open and unmerged. Executable SHA `ccddc414ca623807f21911338302388c8ff60340` passed [push 45098755988](https://github.com/Edison3060/JudgeIt/actions/runs/45098755988) and [PR 45098790539](https://github.com/Edison3060/JudgeIt/actions/runs/45098790539).

| Checkpoint | Status | Pushed commit |
|---|---|---|
| JR-081 | DONE | [009cd9bd1fb9](https://github.com/Edison3060/JudgeIt/commit/009cd9bd1fb916be64472ed0f91d5ba4970fd6a4) |
| JR-082 | IN REVIEW | [30b783cd486f](https://github.com/Edison3060/JudgeIt/commit/30b783cd486f697562201247e33b83a47847be51) |
| JR-083 | IN REVIEW | [09af4de37c56](https://github.com/Edison3060/JudgeIt/commit/09af4de37c56f24081015f018775ebd57bcfc3fd) |
| JR-084 | IN REVIEW | [910afd73aab9](https://github.com/Edison3060/JudgeIt/commit/910afd73aab9b87b9a92084ffe65fa3a2ad29960) |
| JR-085 | IN REVIEW | [8fc560629ff3](https://github.com/Edison3060/JudgeIt/commit/8fc560629ff3d36b971493e010fe15c6b717a61c) |
| JR-086 | DONE | [068f44acf87d](https://github.com/Edison3060/JudgeIt/commit/068f44acf87dfdf7ef192e2c522d3f5842b7920b) |
| JR-087 | IN REVIEW | [5e3762b5b1ff](https://github.com/Edison3060/JudgeIt/commit/5e3762b5b1ff11fb67e3911b3def16f263e8138b) |
| JR-088 | IN REVIEW | [6344fb92418d](https://github.com/Edison3060/JudgeIt/commit/6344fb92418d6d61255a022d22b88c8e0d8c35ca) |
| JR-089 | IN REVIEW | [4bc1bcfd4b40](https://github.com/Edison3060/JudgeIt/commit/4bc1bcfd4b40d097a9da719c25f304d1f782d33a) |
| JR-090 | IN REVIEW | [ccddc414ca62](https://github.com/Edison3060/JudgeIt/commit/ccddc414ca623807f21911338302388c8ff60340) |

## Commands and observed results

| Command | Fixture and expected result | Observed |
|---|---|---|
| `mvn -B -ntp -f backend/pom.xml verify` | Original fields, IDs and digests from fixtures/plogit-multilog.json. Foreign tenant denied, alternate issuer and missing UUID return NOT_FOUND, linked finding edit leaves source unchanged. Bootstrap policy denies GET, PUT and PATCH on the private evidence path with 403. | 48 JUnit passed, 0 failures, errors or skips on Java 21.0.13, Maven 3.10.1 and isolated PostgreSQL 16.16. Existing V1–V3 applied in the new evidence tests and V4 still tested by the import audit suite. |
| `npm --prefix frontend test` | Original source rendering, missing media and inert markup/URL cases. | 15 Vitest passed under CI Node 22.23.5 and also passed locally. |
| `npm --prefix frontend run build` | TypeScript validation and Vite build. | Passed locally and in both CI jobs. |
| `sh scripts/test-session-09-browser.sh` | Run the real component with a synthetic record in headless Chrome. DOM retains newlines, code, link text and filename caveat, with zero active link/media tags and event attributes. | Chrome 157.0.8103.78 passed in both CI jobs. Local Chromium 156 was blocked by denied process socket (exit 134). |
| `sh scripts/test-session-01.sh`, `sh scripts/test-session-02.sh`, `python3 scripts/test-session-04-fixtures.py` | Preserve prior policy, legacy import, decision and OpenAPI regressions. | All passed in both CI jobs. 14 offline and 5 contract Python tests also passed locally. |

The JR-083 entry claimed a local javac run. The local runtime lacked javac (exit 127), as corrected in JR-084. The full Maven compilation and test run passed in both GitHub jobs.

PLogIt producer source checked on 2026-11-23. JsonReportStrategy.java blob `3c04a673f009b4da904d9eac97609c6206b11242` has original source fields and attachment filenames. ExportService.java blob `cc0247c2342249cc9ac117f6f002f4bd13ec2863` still selects approved and optionally exported logs. This is a source read. INT-001 still needs real exported artifacts, re-export/filename reconciliation and authenticated issuer binding.

**READY WITH PROVISIONAL INTEGRATION.** Safe next work is Session 10, JR-091–JR-100, on this same stacked branch. Private transport, client visibility, retention, release scans, production schema and backup review remain open. Keep the private evidence reader and component unregistered until authenticated HTTP/browser, owner policy and genuine producer gates pass. Phase 05 PR remains draft.
