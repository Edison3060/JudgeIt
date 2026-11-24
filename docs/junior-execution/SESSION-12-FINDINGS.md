# Session 12 finding lifecycle and grouping

## JR-111 prerequisite inventory

Baseline `95bf13ec91c3f7fd1b13bf7f47af3eafc5853369`. Verified local backend paths against GitHub blob hashes and the Phase 06 roadmap and product spec. V6 owns draft fields, a stable finding UUID and optimistic revision. `FindingRepository.edit` accepts DRAFT only. `TenantGuard` checks current grants. `BootstrapSecurity` denies private routes in the current scaffold. `FindingEvidenceRepository` is the older V2 association writer. The baseline has no lifecycle transitions or transition audit. Prior executable push CI [45310181701](https://github.com/Edison3060/JudgeIt/actions/runs/45310181701) succeeded. Owner approval remains needed for roles, transitions, reviewer independence, audit retention and authenticated transport.

## JR-112 lifecycle contract

| State change | Provisional authorization | Precondition |
|---|---|---|
| DRAFT to IN_REVIEW | Scoped auditor or lead | Current revision |
| IN_REVIEW to FINALIZED | Scoped lead | Current revision and a different reviewer from the submitter |
| IN_REVIEW to WITHDRAWN | Scoped lead | Current revision |
| Any other transition | Denied | Conflict for authorized callers |

A finding mutation carries its exact server-resolved organization, client, authoring engagement and issuer, UUID, expected revision, and typed action. A transition updates only status and revision. It commits with an audit record containing scope, finding UUID, actor UUID, prior and resulting status, new revision and database timestamp. Auditors cannot change text outside DRAFT. Legacy associations can only write to legacy findings in the V7 service slice. Public error kinds are stable and source evidence remains read-only.

Fixtures exercise submit and independent finalization, direct finalization, stale revision, self-approval, wrong issuer, unauthorized roles, post-review text edits and audit counts. Owner policy remains open on withdrawal/reopening, roles and audit visibility/retention. V7 is disposable and uses no private HTTP routes.

## JR-116 grouping prerequisite inventory

V2 uses JudgeIt finding UUIDs and a many-to-many source link with the original organization, client, engagement, issuer and source UUID. V6/V7 authoring persists an exact engagement/issuer scope and revision. Neither imported log metadata nor current application data supplies approved canonical asset and vulnerability identities. More permissive cross-engagement grouping depends on canonical identity, grants, ownership and visibility decisions. The owner must also decide how to handle finalized findings, multi-asset grouping and recurrence.
