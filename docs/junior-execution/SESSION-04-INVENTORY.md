# Session 04, JR-031 and JR-036: real source and prerequisite inventory

Date: 2026-11-08. Controller: Session 04, JR-031–040, `control/session-state` claim GPT-6-S04-20261108T0947Z. Phase branch `work/judgeit-phase-02` baseline 74f890a21c226ca1f74153e112504426f69223d0, stacked on unmerged Phase01. Reviewer: Builder Lead, source-first self-review.

## JR-031 evidence and finding domain inventory

Verified tree at SHA 74f890a: `backend/src/main/java/io/muzoo/ssc/judgeit/domain` **does not exist**. The only migration is `backend/src/main/resources/db/migration/V1__bootstrap_marker.sql`: a single bootstrap marker, not records or tenancy. Actual running service is Boot 4.1.2/Java21, Spring JDBC/Flyway, PostgreSQL16 in isolated CI; `BootstrapSecurity` permits only GET `/api/health` and denies every other route, without a generated test user. Python consumer `tools/plogit_legacy.py` stages the *unversioned* real producer format under the provisional contract; no imported evidence is persisted or authenticated.

Primary spec: `JudgeIt - Product Spec.md` §§1–5,8 and original Phase02 JR-031–035. Source provenance must use original log UUID and a separate, non-inferred issuer namespace and organization/client/engagement context. Auditor finding UUID differs from source log UUID and can survive engagements. Real producer supplies attachment filenames only, not attachment bytes. Missing: signed issuer/tenant registry, retention/classification/sharing policy DEC-2026-04, final finding-log cardinality and scope policy DEC-2026-06, authorization service (future JR-041–060), real producer exports, database domain model, rollback/retention protocol and integration proof INT-001.

Decision authority: product/privacy owner must approve real record persistence, classification/retention, source namespace and cardinality. Engineering may prepare a **CI-only, reversible provisional SQL model** in `src/test/resources` and typed non-routable model classes; it is NOT authorized as production Flyway V2. Production migration remains IN REVIEW until signed policies, migration/backup review and release checks. No customer evidence or database writes in this session.

Actual source/check: GitHub branch tree for 74f890a and named files read 2026-11-08; `java -version` local OpenJDK 21.0.12.1, exit 0; `mvn`, `docker`, `psql` unavailable locally and GitHub git clone DNS unavailable, so genuine PostgreSQL integration checks must run in GitHub Actions disposable service.

## JR-036 API prerequisite inventory (to be assessed at JR-036)

The phase branch has only `web/HealthController.java`, which returns `{"status":"UP"|"DOWN"}` at `GET /api/health`; no `web/dto`, `web/exception`, OpenAPI or versioned secured API, no validation starter. `application.yml` excludes stack traces/messages from Spring error output. Authentication/tenant grants remain future phase. Original JR-036–040 require versioned DTO/error envelope, bounded paging, 400/401/403/404/409/422 classification and actual hostile probes. A non-routable contract/test slice is safer than adding public data APIs before auth and policy approval.

## JR-036 verified API/error inventory (assessed 2026-11-08)

Actual code SHA 74f890a baseline: `web/HealthController.java` only `GET /api/health`, status up or down; `security/BootstrapSecurity.java` explicit no-users provider, rejects every other HTTP route with 403 until authentication exists. `application.yml` sets server.error.include-message, binding-errors, stacktrace = never. `backend/pom.xml` lacks validation starter, OpenAPI and web DTO/exception packages. Tests `BootstrapHttpTest` verify 200 health and 403 private/POST; `FlywayBootstrapTest` verifies real PostgreSQL16. This is **not** general API error policy or authentication.

Owner pending: DEC-2026-06 actual audience/tenant policy and DEC-2026-04 real-data classification; no production API exposing evidence. Technical maintainer may define a versioned contract for **non-routable** DTOs, structured errors, bounds and safe mapping using existing Spring libraries, and exercise it through isolated unit/MockMvc without opening new endpoints. 401 means unauthenticated when a future authentication entry point exists, 403 means authenticated but unauthorized or bootstrap-denied; do not assert the current bootstrap's 403 is proof of login handling. No accidental public `/api/v1` route.

Expected acceptance: JSON response shape and validation limits, 400 malformed, 401 unauthenticated (future), 403 forbidden, 404 hidden/not-found, 409 conflicting, 422 semantic validation, bounded pagination and no internal/stack text. Observe actual CI tests; private route remains denied by Spring Security. No UI/client shipped in Phase02.
