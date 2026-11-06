# Session 01: requirements baseline and decision review

**Scope:** Only JR-001–JR-010 (phase 01A). **Reference revision:** main commit `7801248ec33ed879b3e9e7010fe6bc2adaca773a` (verified 2026-11-06). **Nature:** Source inventory and review drafts, not an approved role/tenant/schema contract or a running application.

## JR-001: user and role taxonomy prerequisites

Verified primary sources:
- `AGENTS.md`, `planning/README.md`, `docs/junior-execution/SESSION-PROTOCOL.md`, `SESSION-INDEX.md`, `STEP-REGISTER.md`, `STEP-LOG.md`, `SESSION-HANDOFF.md`, `DECISIONS.md`.
- Mirrored `JudgeIt Workspace/Rules to Follow/Master Prompt.md`; `JudgeIt - Product Spec.md`, `JudgeIt - Build Plan.md`, `JudgeIt - Planning Questions.md`; `Suite - Master Spec.md`, `Suite - To Be Scoped.md`, `Suite - Handoff Contracts and Evidence.md`; phase 01 roadmap.
- Actual GitHub recursive tree (59 tracked paths including directories) at the above revision: no `backend/`, `frontend/`, `.github/workflows/`, Java controllers, user or role model, database migrations, executable unit/security tests. Root `docker-compose*.yml` and `Caddyfile` are scaffolding, not authorization evidence.
- The JudgeIt product-spec role language and roadmap mention auditor, lead, viewer and client, but no approved identity hierarchy, tenancy boundary or permission-to-action matrix exists. The build plan expressly leaves JudgeIt authentication role scope open.

Decision owner: repository/product owner. Missing prerequisites: signed role and tenant model, identity lifecycle and privileged administrator semantics, import/review/score/report/export permissions, client evidence access, classification/retention/redaction rules, and corresponding positive/negative authorization fixtures. See DEC-2026-01 and DEC-2026-02. Do not create a server-enforced role enum until these are resolved.

### Proposed role matrix for review ONLY (not operative policy)

| Capability | Auditor | Lead auditor | Internal viewer | Client viewer | Administrative role |
|---|---|---|---|---|---|
| Import upstream evidence | TBD | TBD | TBD | TBD | TBD |
| Read source evidence | TBD | TBD | TBD | TBD | TBD |
| Review and author findings | TBD | TBD | TBD | TBD | TBD |
| Approve scoring and reports | TBD | TBD | TBD | TBD | TBD |
| Export remediation tasks | TBD | TBD | TBD | TBD | TBD |
| Assign/revoke roles and client scopes | TBD | TBD | TBD | TBD | TBD |

The candidate labels are questions, not established product roles. Unknown roles must fail closed after approval; exact HTTP errors cannot be tested without a backend. Fixture sketch: allowed user in authorized organization accesses an approved action; unknown role or cross-tenant user is denied with no state change or evidence disclosure. These are **design-only expected behaviors**, not tests executed.

## JR-006: standalone ownership inventory (record during JR-006 checkpoint)

Pending prerequisite review.

## Current execution constraints

There is no `pom.xml`, `package.json`, deployable service, approved application role schema, or test harness. An empty repository tree with Compose scaffolding cannot prove backend authorization, privacy, import persistence, database credential isolation, or rejection of cross-application queries. Record missing checks as NOT RUN; do not substitute design sketches for passing runtime tests.
