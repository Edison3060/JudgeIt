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

**Approved principle, not application implementation:** `Suite - Master Spec.md` sections 10 and 11 lock four separate products with separate databases, no shared service or filesystem, no live cross-app REST calls or cross-app database joins; handoffs are manual one-way JSON files. `Suite - To Be Scoped.md` confirms that application entity schemas, scopes and handoff file schemas are not locked. Current JudgeIt root is standalone with a single `db` Postgres service, a `pgdata` named volume and local `SPRING_DATASOURCE_URL=jdbc:postgresql://db:5432/...` in the future backend scaffold. Actual runtime configuration, credentials, data ownership migration and connectivity are **not tested**.

### Target architecture sketch, not a running dataflow

```mermaid
flowchart LR
  P["PLogIt capture / its own database"] -->|"manual JSON export / import; current unversioned approved logs"| J["JudgeIt auditor workflow"]
  J -->|"manual remediation-tasks.json, future schema"| X["PatchIt / its own database"]
  J --> JD[("JudgeIt-owned database, distinct credentials")]
```

**Immutable business ownership:** PLogIt owns captured source logs, JudgeIt owns its imported snapshot and separately authored findings/scores/reports; PatchIt owns remediation tickets and long-lived assets; GaugeIt owns posture output. JudgeIt preserves incoming log UUIDs, reports absent attachment bytes/hashes without fabricating them, and must never query upstream or downstream application databases. Source credential mapping and record-level tenant permissions remain pending DEC-2026-02 and JR-007.

**Proposed contract sketch (not approved):**
```typescript
type OfflineEdge =
  | { from: "PLogIt"; to: "JudgeIt"; medium: "manual-json-file"; source: "legacy-unversioned" }
  | { from: "JudgeIt"; to: "PatchIt"; medium: "manual-json-file"; schema: "owner-approval-pending" };
type JudgeItDataOwnership = {
  ownDatabase: true;
  primaryEntity: "finding";
  importedSourceLogIdsPreserved: true;
  foreignDatabaseQueriesAllowed: false;
  runtimeCrossApplicationApiCallsAllowed: false;
};
```
These types encode the architectural direction only; they do not add a new producer field or a locked JSON schema.

**Design fixtures, not exercised HTTP/DB tests:**
- Positive: user manually imports a real PLogIt export file into JudgeIt's own database using JudgeIt-only credentials; manual JudgeIt export goes to PatchIt. Expected: upstream remains unchanged and no cross-app network use occurs.
- Negative: JudgeIt source issues a runtime `GET /api/logs` against PLogIt or performs `JOIN plogit.public.logs` from JudgeIt. Expected: architecture review rejects it and no source/destination state is changed. There is no code or runtime in which to prove this today.

### Security finding and narrow scaffolding correction

On 2026-11-06, the existing dev Compose published `5432:5432` without a host IP, while its prod override used `ports: []`. Docker documents that unspecified bind hosts expose on all interfaces and port mappings are merged rather than erased by an ordinary empty list. Corrected the dev mapping to `127.0.0.1:5432:5432` and used `ports: !reset []` for production so that the inherited mapping is removed. This is a **configuration-only** change, not proof of a deployed system.

Research checked 2026-11-06: https://docs.docker.com/reference/compose-file/services/ (host IP publication); https://docs.docker.com/reference/compose-file/merge/ (reset and port merging); https://docs.docker.com/reference/cli/docker/compose/config (canonical merge verification). Validate support for `!reset` with an installed Docker Compose version and inspect `docker compose -f docker-compose.yml -f docker-compose.prod.yml config` before any deployment. The current tool runtime has no `docker` executable; merged configuration and actual host networking NOT TESTED.

## Current execution constraints

There is no `pom.xml`, `package.json`, deployable service, approved application role schema, or test harness. An empty repository tree with Compose scaffolding cannot prove backend authorization, privacy, import persistence, database credential isolation, or rejection of cross-application queries. Record missing checks as NOT RUN; do not substitute design sketches for passing runtime tests.
