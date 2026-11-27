# JudgeIt Session 18 report approval and PDF evidence

Phase 09 continues on draft PR #9, stacked on unmerged Phase 08. Source assessed from Phase 09 baseline `5f44aa751596af504f2bb69855a3fdfe6d33454c`. Fixtures and services are isolated; report policy and delivery remain provisional.

## JR-171

Reviewed the Product Spec §4.4, Session 17 preview classes and tests, existing TenantGuard and AccessPolicy, frontend route inventory, and draft PR #9 against its Phase 08 base. Found a scoped HTML preview and existing API-deny-by-default baseline, with no Reports page, approval record, trusted snapshot loader, approval route or report persistence. The project owner owns reviewer entitlement and report content, the privacy owner owns disclosure and retention, and security owns scoped authentication and CSRF. Phase 08 sign-off remains open. GitHub confirmed prior executable push 45836272199 and draft PR regression 45836287735 both succeeded. This inventory exercises no new API or migration.

## JR-172

Provisional typed contract: a trusted server supplies an exact scoped report UUID, expected current revision and authoritative report candidates. A scoped Lead Auditor saves and previews a validated snapshot, then approves the exact pending revision. Approval captures the authenticated reviewer UUID, server UTC time and the immutable snapshot. A duplicate approval returns the original receipt; a concurrent draft edit or approval with a stale revision fails. An approved report cannot be replaced under the same ID. The acceptance fixtures will cover an exact successful revision, stale draft, cross-scope, non-lead, missing session and concurrent actions. Keep records in bounded isolated memory until the owner approves production persistence, disclosure, retention and report entitlements.
