# Session 24 CI and release evidence

Phase 12 is stacked on [draft PR #11](https://github.com/Edison3060/JudgeIt/pull/11). [Draft PR #12](https://github.com/Edison3060/JudgeIt/pull/12) holds this work. Production release requires the original Phase 12 approval and evidence.

## JR-231

Verified Phase 12 input `b9b6515f4c2926d1562ac0d1ea7c5960e0aea7dd` and stacked draft PR #12 against GitHub’s ref, tree, Actions and checks APIs. Expected an inventory of actual workflow, tests and image inputs. Observed six phase-scoped workflows, none matching the Phase 12 push or stacked PR base, and zero Actions runs and checks on the input SHA. The branch contains `backend/pom.xml`, `frontend/package.json`, backend Dockerfile, Compose and Caddy templates, HTTP tests and the Phase 11 recovery drill. The frontend package lacks a lint script and lockfile, and its Dockerfile is absent. `BootstrapSecurity` permits only GET `/api/health` and denies every other route. Production Flyway includes only V1. Operations owns runtime and private HTTPS evidence, and the repository owner owns CI requirements and independent review. The rulesets API returned 403, so required branch settings remain unverified.

## JR-232

Exact source SHA must be visible for each CI result. The blocking jobs are Maven verify with disposable PostgreSQL and HTTP tests, npm locked install/lint/test/build and browser smoke, Semgrep, and Trivy source plus built backend image with runtime checks. A failed or skipped job cannot establish readiness. Hosted CI uses synthetic credentials and does not load production configuration, deploy or trigger a release. A private HTTPS startup check, protected endpoints, approved secrets, frontend runtime packaging and a separate approved Operations record are required for release. Use the draft PR base `work/judgeit-phase-11` and a push trigger on `work/judgeit-phase-12`. Existing PLogIt scanner patterns and the GitHub Actions trigger and Trivy CLI references were reviewed on 2026-11-30. Independent review and private staging acceptance are pending.

## JR-233

Added a read-only branch and stacked-PR workflow covering Maven with PostgreSQL, earlier fixtures, browser smoke, frontend lint/test/build, Semgrep, Trivy source and image scans, and a loopback backend container probe. Reused pinned Actions and the scanner pins from PLogIt CI, with no deployment permissions or job. Removed one unused test import surfaced by lint. On the locally materialized snapshot, npm ci, ESLint, 19 Vitest tests, TypeScript/Vite and shell syntax passed. The local lockfile could not be recovered after a browser download exhausted the workspace quota. The committed workflow uses npm install with pinned direct dependencies. CI reproducibility still requires a committed npm lockfile and rerun. Revert this checkpoint on the phase branch to remove the workflow and lint changes, with no application data or migration changes.

## JR-234

GitHub registered the push and stacked PR workflow for candidate `33d6be55cf2ebe65ecca99dc15d0b456b8864925` and created all four jobs per run. [Pull request run](https://github.com/Edison3060/JudgeIt/actions/runs/46339540907) was queued at the initial check. Local verification passed ESLint, 19 Vitest tests and the production frontend build on Node 24.22.3, plus 33 Python regression cases across Sessions 02, 04, 19, 20 and 23. A private staging host, approved credentials and trusted CA/issuer proof were unavailable. Disk exhaustion prevented launching the local Maven, PostgreSQL or Chrome checks after preparation. The hosted push run supplies strongest exact-commit evidence once complete. Browser synthetic tests, bootstrap HTTP and private staging TLS each have distinct acceptance criteria.

## JR-235

Five local configuration assertions passed. They verify Semgrep strict/error flags, both Trivy nonzero-on-finding flags, no bypass and no deploy permissions, loopback publication, and a 503/DOWN expectation after stopping the disposable database. Both hosted runs for `33d6be5` concluded failure with no executed steps in all four jobs. GitHub’s job log endpoint returned BlobNotFound. This establishes absent CI evidence, without identifying the failure cause or demonstrating an actual scanner, missing-secret or unhealthy-staging rejection. The release checker will give each missing gate a stable code. Missing release evidence never authorizes any deployment.

## JR-236

Reviewed the mirrored planning handoff, actual `SESSION-HANDOFF.md`, `STEP-REGISTER.md`, Phase 11 recovery drill, Session 23 fixture notes, three contract schema files and the production migrations tree. The historical handoff is a planning snapshot. Live runtime has only V1 bootstrap. The authoritative acceptance sources are the current phase branch, exact-SHA GitHub checks, signed producer/consumer verification, approved environment and independent review. PLogIt and PatchIt own their respective boundary attestations. Privacy owns artifact handling and retention. Operations owns private HTTPS, credentials, recovery proof and the rollout authorization. Release review owns final acceptance. No authentic producer artifact, signed native consumer proof or authorized private runtime is attached.

## JR-237

`judgeit.release-handoff/1` carries the exact candidate SHA, environment, accepted JR IDs, schema labels, fixture paths, Flyway runtime and test-only versions, outstanding decisions, rollback reference and safe next task. A record may include exact-SHA success results for each named CI job and separately attach exact-SHA references for authentic production-side evidence, protected import, native PatchIt, Privacy, Operations, approved private HTTPS, Phase 11 and independent security and release reviews. Missing, failed, synthetic or mismatched evidence leaves the release blocked. A complete record may only be submitted for human review. The checker never deploys, reads secrets, signs anything, validates external attestations or grants approval. Review of the format is pending.

## JR-238

Added `tools/release-handoff.mjs`, a bounded UTF-8 JSON CLI, a synthetic handoff example and Operations runbook. The checker accepts only known field names and displays stable gate codes. It reads a supplied file and emits a local verdict, has no network or mutation path, and never returns a release-success exit code. Executed the exact core function in the available JavaScript runtime and observed BLOCKED with 15 expected reasons for the synthetic record. The workspace launcher is still blocked, so the Node CLI entry point has not run locally. No runtime source, migration, production template or cross-app schema changed. Revert the checkpoint to remove the advisory checker and document. The Phase 12 acceptance decision remains with the named reviewers.

## JR-239

Replayed the committed example and seven contract cases against the exact checker implementation in the hosted JavaScript evaluator. The synthetic record was blocked with all required reasons. A complete staging-shaped test record returned REVIEW_REQUIRED, with no deployment or approval. The test suite is committed for `node --test` and connected to the frontend CI job. The runbook provides clean-checkout Maven, npm, browser, HTTP, Docker and recovery commands. A fresh end-to-end launch using those instructions and private staging infrastructure remains unverified because local shell launch fails and hosted jobs are not executing steps.

## JR-240

`node --test tests/session24/release-handoff.test.mjs` passed all seven cases under Node 24.22.3. Missing authentic producer evidence, Privacy, Operations, or private HTTPS independently returned BLOCKED. Failed/skipped/missing CI, stale hashes, malformed records and synthetic-only inputs were rejected. The CLI returned exit 1 with stable codes for the synthetic fixture, an absent record, and an incorrect candidate SHA. The checker exposes only its verdict and reasons and has no write or network path. Also recovered and verified the npm lockfile, switched the workflow and runbook to npm ci, and confirmed locked install, lint, 19 Vitest cases, frontend build, actionlint 1.7.11, and shell syntax. Chrome 158 passed both browser suites, including 320 px and 1280 px fixtures. The pinned PatchIt smoke passed with two synthetic candidates and an idempotent replay. Overall release verification is still blocked pending hosted CI, scanner, Docker and private staging evidence and independent approvals.
