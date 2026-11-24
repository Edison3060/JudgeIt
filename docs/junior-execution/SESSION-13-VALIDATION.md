# Session 13 validation

Executable `429bc5f3f829d08e6b7041ac8445f9643d0b79a5` passed [push CI](https://github.com/Edison3060/JudgeIt/actions/runs/45412140899) and [draft PR CI](https://github.com/Edison3060/JudgeIt/actions/runs/45412150103). The PR test merge `7601cffc3b6d72bc67ef22f1a7eac60d7500decf` and executable push have the same tree `0667cce1a72e906d6acbc501deb53189cd189a64`. Draft [PR #7](https://github.com/Edison3060/JudgeIt/pull/7) stacks on [PR #6](https://github.com/Edison3060/JudgeIt/pull/6) at `e1ba3aeb54ee892daed891fb36b8b2488006c974`.

## Verification

- GitHub Actions ran `mvn -B -ntp -f backend/pom.xml verify` on Java 21 with PostgreSQL 16.16. It passed 70 JUnit tests with zero failures, errors or skips, including five vector/score validation tests, two published-score and edge-case tests and three new scoped persistence cases. The synthetic evidence fixture was `fixtures/plogit-multilog.json`. V9 migrated once per disposable schema and zero times on repeat.
- The same workflow passed `sh scripts/test-session-01.sh` (37 domain and 16 adapter assertions), `sh scripts/test-session-02.sh` (14 tests), `python3 scripts/test-session-04-fixtures.py` (5 tests), `npm --prefix frontend test` (16 Vitest), `npm --prefix frontend run build` (TypeScript and Vite) and `sh scripts/test-session-09-browser.sh` (Chrome 157.0.8103.78 evidence smoke).
- Local Maven 3.9.12 verify with Azul Java 21.0.9 and isolated PostgreSQL 16.9 passed the same 70 JUnit tests. A workspace temp directory and an explicit Mockito test JVM agent handled sandbox defaults. Node 24.22.3 ran the local Vitest/build and the local Java/Python checks passed. Local Chromium could not create its Unix socket. GitHub Actions completed that smoke.
- Earlier local verification exposed a copied safety fixture with `VA:H` instead of FIRST's `VA:N`. The reference and pinned engine both returned 8.6 after the input was corrected. The first Maven attempt also found the workspace JRE lacked development files. Validation resumed using a full JDK and the workspace's configured certificate trust.
- Checked all 11 changed executable, workflow and test paths on GitHub against the tested local copies. No customer or production data was used.

## JR checkpoints

| JR | Status | Pushed SHA | Verified evidence |
|---|---|---|---|
| JR-121 | DONE | [`c2d89891`](https://github.com/Edison3060/JudgeIt/commit/c2d89891c1fa55af08b4dea58da3a5d1411a5877) | Inventory CVSS validation prerequisites |
| JR-122 | IN REVIEW | [`b3c433a1`](https://github.com/Edison3060/JudgeIt/commit/b3c433a1213cad4585208dbd39204459324f2469) | Specify versioned CVSS vector and assessment contract |
| JR-123 | IN REVIEW | [`24b2b3ee`](https://github.com/Edison3060/JudgeIt/commit/24b2b3eefe7d1664ddda94f69b690379276b11ef) | Implement strict CVSS vector parsing and score types |
| JR-124 | IN REVIEW | [`2a539be5`](https://github.com/Edison3060/JudgeIt/commit/2a539be5bd913f11c51c7ccbea5adacbcf7f954a) | Verify published vector parsing and severity labels |
| JR-125 | IN REVIEW | [`4f5ded6d`](https://github.com/Edison3060/JudgeIt/commit/4f5ded6de97ee3568f361296344394907feb8499) | Verify invalid CVSS vectors and score rejection |
| JR-126 | DONE | [`61bab3c5`](https://github.com/Edison3060/JudgeIt/commit/61bab3c5188147ac96d5920f9eed2d8b2b7b0459) | Inventory calculator and finding lifecycle integration |
| JR-127 | IN REVIEW | [`49024531`](https://github.com/Edison3060/JudgeIt/commit/49024531f2498067bd8c6ba18e6217c60f3f2348) | Specify server-calculated scoring and revision semantics |
| JR-128 | IN REVIEW | [`9dfc2fe2`](https://github.com/Edison3060/JudgeIt/commit/9dfc2fe2f7f6c70569c81b3eb7c51429f367fe79) | Implement guarded CVSS calculation and assessment storage |
| JR-129 | IN REVIEW | [`8518119e`](https://github.com/Edison3060/JudgeIt/commit/8518119ee9f2e01b3b662c4b85d9616e13f69df2) | Verify FIRST scoring and assessment round trip |
| JR-130 | IN REVIEW | [`429bc5f3`](https://github.com/Edison3060/JudgeIt/commit/429bc5f3f829d08e6b7041ac8445f9643d0b79a5) | Verify rejected and concurrent CVSS edits |

## Handoff

READY WITH PROVISIONAL INTEGRATION. Session 14 covers JR-131–JR-140 on this branch after the controller advances. Owner decisions remain open for CVSS legacy acceptance, lifecycle, visibility, retention, production schema, authenticated HTTP/CSRF and the scoring dependency's formal release review. Phase 06 policy, authentic PLogIt exporter/re-export and issuer mapping, release scans, backups and PatchIt contract verification remain open. PR #7 stays draft.
