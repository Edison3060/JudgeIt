# Session 24 CI and release evidence

Phase 12 is stacked on [draft PR #11](https://github.com/Edison3060/JudgeIt/pull/11). [Draft PR #12](https://github.com/Edison3060/JudgeIt/pull/12) holds this work. Production release requires the original Phase 12 approval and evidence.

## JR-231

Verified Phase 12 input `b9b6515f4c2926d1562ac0d1ea7c5960e0aea7dd` and stacked draft PR #12 against GitHub’s ref, tree, Actions and checks APIs. Expected an inventory of actual workflow, tests and image inputs. Observed six phase-scoped workflows, none matching the Phase 12 push or stacked PR base, and zero Actions runs and checks on the input SHA. The branch contains `backend/pom.xml`, `frontend/package.json`, backend Dockerfile, Compose and Caddy templates, HTTP tests and the Phase 11 recovery drill. The frontend package lacks a lint script and lockfile, and its Dockerfile is absent. `BootstrapSecurity` permits only GET `/api/health` and denies every other route. Production Flyway includes only V1. Operations owns runtime and private HTTPS evidence, and the repository owner owns CI requirements and independent review. The rulesets API returned 403, so required branch settings remain unverified.
