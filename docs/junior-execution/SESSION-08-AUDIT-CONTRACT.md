# Provisional import receipt and audit contract

JR-077 defines the isolated UI boundary and transaction for JR-078–080.

| Field | Meaning |
|---|---|
| `counts.batchId` | Stable JudgeIt batch UUID. An exact-file retry in the same scope reuses it. |
| `counts.newSourceLogs`, `counts.reusedSourceLogs` | Separate outcomes for the selected records in this upload. Their sum equals the number of receipt source references. |
| `counts.unknownOmittedLogs` | Producer total minus selected PLogIt logs. Most producer states are unavailable in this file and the omitted records cannot be classified here. |
| `counts.repeatedFile` | True when the same scope already has an identical file. |
| `sourceEngagementId` | Positive decimal text preserves the producer numeric ID without JavaScript precision loss. |
| `sources[].sourceLogId`, `sources[].missingAttachmentBytes` | Original UUID and whether the record has filename-only attachment references. Read-only and no media links or raw body. |
| `audit.eventId`, `audit.actorId`, `audit.attemptedAt` | Server-issued event UUID, actor UUID from the session, UTC time from the server. Successful repeats append their own event to the original batch. |

Audit insertion and journal mutation share a single database transaction. A conflict or audit failure leaves no new records and produces no success receipt. Rejected upload attempt retention requires separate privacy policy. The disposable test V4 schema stores scoped batch lineage, actor, time and new/reused counts. The UI validates receipt shape and counts before showing success, clears stale receipts on retry and shows a fixed failure message rather than displaying server internals.

Acceptance fixtures cover first import of two new, zero reused and two omitted, replay of zero new and two reused, and transaction failure after journal writes. The UI test double is not a production route. Actor visibility, real login, retention, authoritative issuer mapping and browser-to-server acceptance remain open.
