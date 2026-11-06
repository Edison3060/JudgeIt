# Session 01 approved direction and executable policy baseline

**Owner authorization:** 2026-11-06, “Do what you recommend, then proceed until the step you are supposed to.” This approves the three previously recommended directions in DEC-2026-01/02/03, not an unspecified evidence-retention interval, a complete PLogIt producer schema, or a production deployment.

## Roles and tenant contract (JR-002)

The proposed domain roles are `AUDITOR`, `LEAD_AUDITOR`, `VIEWER`, `CLIENT_VIEWER` and `ADMINISTRATOR`. Role assignments belong to a JudgeIt organization, with explicit client and engagement grants for content access. Authorization is evaluated in the Java domain policy with a principal, action and resource; a mismatched organization, absent grant, unknown role or missing resource is denied by default.

| Action | Auditor | Lead auditor | Viewer | Client viewer | Administrator |
|---|---|---|---|---|---|
| Import evidence | Yes | Yes | No | No | No |
| Read raw evidence | Yes | Yes | No | No | No |
| Review finding | Yes | Yes | No | No | No |
| Score finding | Yes | Yes | No | No | No |
| Approve report | No | Yes | No | No | No |
| Read finalized report | Yes | Yes | Yes | Yes | No |
| Export remediation | No | Yes | No | No | No |
| Manage organization membership | No | No | No | No | Yes |

All content grants require matching organization, client and engagement, including for internal roles. Membership management is organization-scoped and only the administrator may perform it; the administrator does not automatically gain evidence or reports access. Only **finalized** reports are readable through the read action. These exact cell assignments are conservative **engineering defaults** implementing the owner's approved direction; they require action-by-action owner sign-off before real customer data or deployed access control is permitted.

The policy class has no HTTP/session/CSRF integration or persistence yet. It cannot infer a trusted principal from a request. Phase 02 and 03 must wire verified identities and tenant memberships, ensure every endpoint calls the policy, log sensitive decisions, enforce resource ownership in database queries, and run integration/IDOR/CSRF tests. No production auth claim is made here.

## Standalone ownership contract (JR-007)

JudgeIt stores only JudgeIt-owned state and uses only its own database credentials. Legal transfer edges are PLogIt -> JudgeIt and JudgeIt -> PatchIt via **offline JSON files**, never runtime REST, shared DB tables, cross-app DB joins or backward handoffs. Preserve the original PLogIt UUID as an upstream provenance reference. A JudgeIt-local organization UUID and a separately selected source issuer namespace prevent collisions. Source issuer namespace is **import context chosen by JudgeIt**, not a field invented in PLogIt's unversioned JSON. JudgeIt's finding IDs are separate local IDs. The source payload is defensively copied in the boundary model so that code cannot mutate the imported snapshot through its byte-array accessors.

| Design fixture | Expected |
|---|---|
| Known auditor with matching organization/client/engagement imports | Allowed in policy unit test |
| Viewer or unknown role imports | Denied with `ACCESS_DENIED` or `UNKNOWN_ROLE` |
| Client reads unfinalized report or raw evidence | Denied |
| Admin touches another organization | Denied |
| PLogIt -> JudgeIt offline transfer | Allowed at policy boundary |
| JudgeIt -> PatchIt offline transfer | Allowed at policy boundary |
| Runtime PLogIt HTTP / foreign database / backwards / skipped transfer | Denied with stable error |
| Same upstream UUID under different source namespace or organization | Distinct source reference |
| Mutation through imported snapshot accessor | No mutation of held bytes |

The Java implementation is a **domain policy slice**, not a working JSON parser, import/export endpoint, persistent database, HTTP authorizer, or cryptographic provenance verification. No new producer JSON field is assumed. The exact upstream source-issuer identifier registry, evidence classifications, deletion/retention periods, client-sharing policy, finding-to-evidence cardinality, and final integration contracts remain owner-scoped before actual data storage or customer-facing deployment.

## Verification plan and rollback

Execute `sh scripts/test-session-01.sh` with Java 21 JDK. It compiles the two Java policy classes and the synthetic tests in a temporary directory and removes the build on exit. This is a narrow policy test, not Maven, PostgreSQL, HTTP, frontend or end-to-end acceptance. Rollback is to revert the policy classes, test and script without changing application data because no migration, database or endpoint exists.

**Research accessed 2026-11-06:** https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html ; https://cheatsheetseries.owasp.org/cheatsheets/Multi_Tenant_Security_Cheat_Sheet.html ; https://docs.docker.com/reference/compose-file/merge/. Official guidance supports deny-by-default, checking object-level scope and isolating tenant resource access. Research is not test evidence.