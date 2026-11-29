# Session 22 recovery and accessibility evidence

Phase 11 stacks on unmerged Phase 10 at `763125d27cb3b6f17f2bede8ae5ae258dfa27727`. Baseline Phase 11 head is `9ad6a510aacc0f422bbe62233103cc16bc5b79b7`. Builder Lead self-review.

## JR-211

The phase tree and source confirm Postgres 16 in Compose and CI. The application migration is V1 only. Test-only V2/V3 create immutable source records and import journals. Finding records can be seeded against V2 and report approvals remain process-local, with no report snapshot migration. Existing Flyway tests cover transactional failure. The branch tree contains no operations runbook or backup harness. Operations owns recovery access and RPO/RTO. Privacy owns data classification, retention and redaction. The release reviewer owns rollback and serving approval. Planned evidence is synthetic CI recovery only.

## JR-212

Defined archive integrity, tenant/evidence/finding and journal checks, rollback procedures, readmission controls, redaction boundaries and decision owners. Retention duration, RPO/RTO, legal holds, authoritative staging permissions and real report recovery need approval. The PostgreSQL 16 documentation confirms single-transaction restores stop on error.

## JR-213

Added a shell library for an isolated PostgreSQL 16 container, temporary owner-only artifacts, checksum validation, transactional restore and exact snapshot comparison. `sh -n scripts/session-22-recovery-lib.sh` passed. The integration drill and runtime results follow in JR-214 and JR-215.

## JR-214

The drill builds test migrations V2/V3 and seeds one scoped tenant, original source UUID, import batch, linked finding and fixture-only report revision. The verifier requires one complete source snapshot, verifies digest and association invariants and compares exact rows after restore. Shell syntax passed. The local drill could not create a default temporary directory. PostgreSQL runtime evidence is pending GitHub Actions.

## JR-215

Added assertions for a transactional restore conflict with one untouched existing table, valid archive with missing journal association, archive digest mismatch, and rejection of a restored immutable journal update. Shell syntax passed. On retry with a scoped temporary directory, the runtime drill reported `docker: not found` locally. GitHub Actions runtime evidence is pending.

## JR-216

Reviewed App routes, AppShell, Login, Imports, ReviewQueue, EvidenceDetail, SLA and existing Chrome smoke. Live client only exposes protected empty states, and isolated import/review components have no release-approved transport. The report HTML renderer has semantic markup and the PDF exporter lacks verified assistive-technology support. CSS permits long values and native file controls to force overflow at narrow widths. AppShell uses route focus, with skip-link behavior untested in the existing browser script. Frontend owns reflow/focus fixes. Accessibility and product reviewers own assistive-technology acceptance and complete authenticated workflow.

## JR-217

## Responsive client contract

Check the protected shell and isolated import and review components at 320 and 1280 CSS pixels. Long opaque IDs, exact evidence text and filenames remain readable without whole-page horizontal scrolling. Keep a visible keyboard focus outline, a working skip link to the main landmark, an accessible name for the file input and text errors. The input exposes `aria-invalid` and an associated error only for file validation failures. Failed transport leaves the receipt hidden and emits a plain-language alert. Findings and Reports remain truthful empty states where server workflow is unavailable.

The browser fixture exercises the real UI components with local synthetic state and the real protected shell with a synthetic session response. A successful browser run proves those bounded interactions. The approved live import, review, finding and report path, screen-reader smoke including accessible exported reports, whole-application contrast review and a full WCAG assessment are open acceptance items.

Reference checked 2026-11-29. [WCAG 2.2 reflow](https://www.w3.org/WAI/WCAG22/Understanding/reflow.html) and [error identification](https://www.w3.org/WAI/WCAG22/Understanding/error-identification).


## JR-218

The real shell now provides an explicit keyboard focus target during loading and skip activation. CSS wraps long text and constrains form controls, with visible focus styles. Import file validation associates a text error with the input; transport failures retain the existing alert behavior. Empty review results are announced. After fetching three existing fixtures omitted from the initial local materialization, `npm --prefix frontend test` passed all 19 tests and `npm --prefix frontend run build` passed TypeScript and Vite. Browser and manual acceptance are separate.

## JR-219

Local Chromium 131.0.6778.0 passed the browser fixture at 320px and 1280px. The checks used browser key events for skip, visible focus, navigation, import submission and review. Finding and report views showed the real empty states. The initial fixture had an overlength synthetic display name and used Enter on the import button. The final fixture met the session display-name cap and used Space for buttons. Reflow compares scroll width to the viewport client width, which excludes a vertical scrollbar. Real persistence and the live protected flow remain open.

## JR-220

Local Chromium 131.0.6778.0 passed at 320px and 1280px. A bad filename exposes the associated input error. A malformed import response clears invalid-file state and shows the generic alert, with no accepted receipt or queue mutation. Actual Tab events proceed from the file input through submission to the review select. The report empty state has no download action. Independent screen-reader review and live export failure remain pending. Fixed an assertion selector quoting error before the successful rerun.

## Verified session checkpoint

[Push CI](https://github.com/Edison3060/JudgeIt/actions/runs/46214356363) and [stacked PR CI](https://github.com/Edison3060/JudgeIt/actions/runs/46214361196) passed for executable `12742d2bb5b736c2045eab5aa18034fe8c269d62`. GitHub's PR merge test commit `af01dd75d3dea759ad216cc3a255b63737468577` and the executable share the same tree. The PR base is Phase 10 at `763125d27cb3b6f17f2bede8ae5ae258dfa27727`.

- `mvn -B -ntp -f backend/pom.xml verify` passed 118 JUnit tests with zero failures, errors or skips on Java 21.0.13.1 and Maven 3.10.2.
- `sh scripts/test-session-22-recovery.sh` exited zero on PostgreSQL 16.16. Observed `RECOVERY_FIXTURE_RESTORED`, `RECOVERY_JOURNAL_IMMUTABLE`, `RECOVERY_TRANSACTION_ROLLED_BACK`, `RECOVERY_INCOMPLETE_JOURNAL_REJECTED` and `RECOVERY_BAD_DIGEST_REJECTED`.
- `npm --prefix frontend test` passed 19 Vitest tests. `npm --prefix frontend run build` passed TypeScript and Vite 6.4.6.
- `sh scripts/test-session-09-browser.sh` and `node frontend/browser-fixtures/run-session-22.mjs "$(command -v google-chrome)"` passed in Chrome 158.0.8127.36. The new browser fixture reported both positive and failure checks at 320 px and 1280 px.
- Existing Java policy, Python fixture, OpenAPI and legacy/native remediation checks passed.

Operations and Privacy approval, staging restore and timed recovery objectives, real report snapshot and audit durability, protected HTTP workflow, manual screen-reader and report accessibility review, human release/security review and authentic integration still require evidence. INT-001 and INT-002 remain provisional. No production migration was added. [PR #11](https://github.com/Edison3060/JudgeIt/pull/11) remains draft and unmerged.

**READY WITH PROVISIONAL INTEGRATION.** Safe development can continue in Session 23 for JR-221–JR-230 on `work/judgeit-phase-12`, stacked on Phase 11. The live controller remains authoritative.

- [JR-211](https://github.com/Edison3060/JudgeIt/commit/36629ecbf3029c752bf2934d154ccaa728ede708)
- [JR-212](https://github.com/Edison3060/JudgeIt/commit/ccbc425266cb91e7bc2e1df3187c4614a22b72b9)
- [JR-213](https://github.com/Edison3060/JudgeIt/commit/5fc94d8e8cb8acd71f5cc5ec978570ee25623503)
- [JR-214](https://github.com/Edison3060/JudgeIt/commit/34f322cfe55869c7624738a10aecd6817166fc1d)
- [JR-215](https://github.com/Edison3060/JudgeIt/commit/2d729db4a8acd8af1a6fb43c02daee3347919485)
- [JR-216](https://github.com/Edison3060/JudgeIt/commit/4f87a5fb5ff92944af354ab67c2252f2929797ae)
- [JR-217](https://github.com/Edison3060/JudgeIt/commit/2fec0480c98a5194ad379449dd93d37b86efbb6c)
- [JR-218](https://github.com/Edison3060/JudgeIt/commit/04fc2f9509fc25591daebe900e8afc89021a4e46)
- [JR-219](https://github.com/Edison3060/JudgeIt/commit/0338faf8d4ce395e8e00b26537f04fbcc8a5af19)
- [JR-220](https://github.com/Edison3060/JudgeIt/commit/12742d2bb5b736c2045eab5aa18034fe8c269d62)
