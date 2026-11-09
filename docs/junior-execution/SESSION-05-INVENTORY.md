# Session 05 JR-041/JR-046 verified source inventory

Date: 2026-11-09 (UTC). Parent: `c0532ac44f9ef0469cb162585be148ed878dbb45` from `work/judgeit-phase-02`; new phase03 stacked on that branch because Phase01/02 draft PRs remain unmerged.

## Auth/session JR-041

- Present: `backend/pom.xml` Boot 4.1.2, Java 21, `spring-boot-starter-security`; `BootstrapSecurity.java` permits only GET `/api/health`, denies every other route, uses STATELESS, no form/basic login and no bootstrap users. `BootstrapHttpTest` confirms baseline health 200 and private 403, not 401.
- Absent per recursive tree: `AuthController.java`, `frontend/src/lib/auth.ts`, login/signup/invite implementation, credential-backed identity store, session lifecycle/rotation/revocation, browser shell, cookie policy, CSRF tests, published auth OpenAPI, auth audit event and tenant memberships. Flyway runtime V1 bootstrap marker only; test-only V2 domain tables do not establish approved production identity policies.
- Owner decisions: DEC-2026-04 and DEC-2026-06 classification/tenancy/issuer/cardinality/retention; approval of invite-only versus signup, session TTL, MFA, lockout, credential recovery and browser cookie domains is missing. Do not auto-grant authority or create known default credentials.
- Recommended reversible implementation: a no-route, in-memory synthetic session lifecycle + BCrypt credential verification adapter, fail-closed by default, with tests and contract documentation. No public HTTP auth until signed owner policy, production identity persistence and CSRF hardening.

## Tenant scope JR-046

- Present: `AccessPolicy.java` with provisional organization, client and engagement grants; `SourceLogIdentity`, `FindingIdentity`, `FindingSourceLink` typed domain models; CI-only Flyway V2 with composite ownership constraints. `ApiExceptionHandler` is a non-authorizing exception mapper.
- Absent: `TenantGuard.java`, trusted membership resolver, secured evidence/finding/export HTTP controllers, production tenant schema and repository predicates, end-to-end IDOR tests. No client-supplied tenantId can be treated as a trusted principal.
- Owner/reconciliation: final client sharing and roles remain with product/privacy owner; until signed, guard synthetic fixture principals and keep production endpoint policy denyAll. JR-047/048 will not claim actual isolation for unbuilt endpoints.

## Reproduce inventory

`GET /repos/Edison3060/JudgeIt/git/trees/work/judgeit-phase-02?recursive=1`, `fetch_file` of the named files and Session04 handoff, read 2026-11-09 UTC. No local checkout/network; source inspection succeeds via connected GitHub. No production deployment, authentic PLogIt import or PatchIt export.
