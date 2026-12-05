# Session 10 evidence review contract

## Review queue (JR-091–095)

The queue is a JudgeIt-local, provisional read and write model. It uses an exact server-resolved organization, client, engagement and issuer. Use the existing read permission for lists and the scoped auditor review permission for writes. The service resolves the actor from the current server session, and the database supplies the time. Live HTTP wiring depends on approved server-side scope binding and CSRF enforcement.

List imported items by original source UUID with an optional disposition filter and a bounded UUID cursor. The view carries the original UUID, title and source review state plus a separate auditor disposition. An item with no decisions is PENDING with revision 0 and no actor or date. Accepted states are PENDING, REVIEWED, LINKED and NOT_ACTIONABLE. Each write appends a timestamped decision at the next revision. PENDING lets an authorized reviewer reopen an item. LINKED requires a persisted evidence association. Concurrent writes for the same revision or replays of an old revision return CONFLICT. Unknown state returns BAD_REQUEST. The original import and provenance stay immutable.

Fixtures use two original source UUIDs from `fixtures/plogit-multilog.json`. Expected accepted flow is list, filter, review, re-query with actor/date, then reopen. Rejected flows cover invalid state, foreign scope, unauthorized role and stale revision. Raw journal fields and row counts are checked after writes.

## Finding associations (JR-096–100)

Use the existing V2 composite relationship and the typed FindingIdentity, SourceLogIdentity and FindingSourceLink. A finding belongs to one organization/client. A source identity includes organization, client, engagement, issuer and original UUID. A finding may reference multiple logs. Logs may support multiple findings. The service takes the engagement and issuer from the trusted server scope and checks the active role and grants before touching storage. Reads only return links in that scope and page by original source UUID.

Write with the scoped review permission. Read with the scoped evidence permission. A duplicate is CONFLICT. An absent source or finding in the authorized scope is NOT_FOUND on write. A foreign scope is ACCESS_DENIED before consulting the repository. Missing or foreign references never create associations. A read returns only association references, with an empty scoped page when no matching links are visible. Link writes do not update provenance, source review state or the auditor disposition. A reviewer can separately record LINKED after a link exists.

The positive fixture adds two imported logs to one finding and one log to a second finding, then re-queries the original UUIDs and import provenance. The negative fixture checks cross-tenant and duplicate rejection, plus unknown source and finding. Findings are disposable fixture rows pending the separate lifecycle phase.

## Approval gates

Provisional role, scope, status and retention choices require owner approval before authenticated delivery. The migration is disposable test data only. Keep previous Flyway migrations immutable. Roll back locally by reverting the readers and writers and discarding the isolated schema. A production migration and rollback plan require separate approval.
