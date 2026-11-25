# Session 14 finding references and priority

## Reference inventory and provisional contract

The Phase 07 baseline at `4e1962717781f57f15c9865736a64f8577c280b7` has finding authoring, lifecycle, grouping and V9 CVSS assessment persistence. The domain has no typed finding reference, web DTO, or finding detail view. V9 reports CVSS independently of finding authoring revisions. Phase 06 sign-off, durable schema, issuer and retention approval, and production HTTP/CSRF remain open. JudgeIt owns reference metadata. The owner decides catalog coverage, verification requirements, visibility and retention.

For the isolated V10 slice an exact-scope auditor or lead may append a reference to a Draft at its expected revision. The typed service takes catalog, identifier, canonical link and a supplied verification date. The record retains catalog source, date, actor and resulting revision. Existing findings start with an empty list. A duplicate, stale revision, non-Draft or limit of 100 returns CONFLICT. Invalid inputs return BAD_REQUEST. Other issuer findings return NOT_FOUND. Reads preserve authoring order. Recording a link does not assert exploitability, query a catalog or change source evidence.

Positive fixtures use CVE-2026-123456, CWE-79 and A01:2025. The CVE is synthetic and the OWASP link points to the selected edition's index. Rejection fixtures include a short identifier, an unsupported URL scheme and an unapproved host. Initial support covers OWASP Web Top 10 2021 and 2025. Catalog references checked on 2026-11-25.

- https://www.cve.org/Resources/Media/Archives/OldWebsite/cve/identifiers/syntaxchange.html
- https://cwe.mitre.org/data/definitions/79.html
- https://top10.owasp.org/2025/0x00_2025-Introduction/

Rollback is disposal of the isolated schema or reversion of the local checkpoint. A production migration, HTTP route, client rendering and PatchIt serialization require their own approvals and verification.

## Priority inventory and open decisions

The Phase 07 baseline had a complete scoped CVSS assessment adapter (V9), a standalone lifecycle and scoped authoring. No priority service, priority audit table, scoring-aware FindingDetail component, or SLA policy implementation existed. AccessPolicy already models exact organization, client and engagement grants. JudgeIt owns its local priority. The owner must approve priority vocabulary, override authority, rationale visibility and retention, and any relationship to downstream SLA. Phase 06 and Phase 07 acceptance remain open.
