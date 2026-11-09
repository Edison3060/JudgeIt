# Session 05 tenant authorization contract, JR-047

**Status:** `judgeit.tenant.s05.v0` engineering-only proposal dated 2026-11-09, NOT product/privacy approved. Current live Spring Boot `BootstrapSecurity` permits only GET health. No new tenant/finding/evidence/export HTTP route or user schema is accepted by this document. JR-048 may implement a reversible fail-closed Java guard, not production policy.

## Typed boundary

`TenantGuard.require(String opaqueSession, AccessPolicy.Action action, AccessPolicy.Resource persistedResource) -> AccessPolicy.Principal` or generic `UNAUTHENTICATED` / `ACCESS_DENIED`. It obtains `SessionRegistry.Identity(userId, organizationId)` from a server-held opaque session token, then `MembershipDirectory.activePrincipal(userId)` from trusted server-owned records. It rejects an absent session, absent/inactive membership, organization mismatch between session and membership or resource, missing client or engagement grants, and all role/action violations. Caller must fetch `persistedResource` using server-constrained organization/client/engagement predicates, never trust an ownership value sent in an HTTP header/body/query. Error response bodies must not disclose whether a foreign UUID exists.

**Production scope pending:** The CI-only V2 tables model sources with sourceLogId original PLogIt UUID and findings with independent UUIDs; an authorized finding may span engagements only if later approved cardinality and proper scope lookup exist. Production membership table, record sharing, tenant claims, account lifecycle, row-level constraints and 401/403/404 API mapping require DEC-2026-04/06 owner policy. Do not hardcode an enterprise role for all tenants or allow administrator to read evidence by implication.

## Synthetic acceptance matrix

| Test | Trusted session/membership | Resource/action | Expected |
|---|---|---|---|
| A+ | UserA/OrgA active AUDITOR with ClientA/EngagementA grants | OrgA/ClientA/EngagementA READ_SOURCE_EVIDENCE | allow, returns trusted Principal |
| B- | Same A session | OrgB/ClientB/EngagementB same action | generic ACCESS_DENIED |
| Client- | Same A session | OrgA/ClientB/EngagementB | ACCESS_DENIED |
| Mutated session- | Randomly changed opaque handle | OrgA/ClientA/EngagementA | UNAUTHENTICATED |
| Membership- | UserA session, resolver absent/mismatched OrgB | OrgA/ClientA/EngagementA | ACCESS_DENIED |
| Guess- | Authenticated A user guessing foreign or sequential object ID | Never returned by tenant-scoped query | no foreign record or leak, pending real SQL/HTTP integration |

Fixture `fixtures/tenant-05-cases.json` contains only explicit synthetic UUIDs and expected decision codes, not real account credentials or customer evidence. Java test suite should exercise guard positive and negative cases; later database and real HTTP tests must prove filter and query scope, not merely direct method calls. Rollback removes guard and tests, no Flyway schema or source UUID is changed. Reviewer Builder Lead for prototype, product/privacy owner approval PENDING.
