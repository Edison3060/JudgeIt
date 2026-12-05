# Session 07 JR-062: Java PLogIt legacy envelope contract

**Status: PROVISIONAL, owner/producer approval pending.** 2026-11-11T19:27:36.512Z. Source: Suite - Handoff Contracts and Evidence, exporter snapshot 28aa156, existing Python tools/plogit_legacy.py and contracts/plogit-legacy-v0.schema.json. Implement JudgeIt-only `judgeit.plogit.legacy.v0`, **not a field emitted by PLogIt**. Reviewer: Builder Lead; owner decision DEC-2026-04/06 remains PENDING.

## Typed boundary

`LegacyPLogItParser.stage(byte[] raw)` -> immutable `StagedImport(long sourceEngagementId, String engagementName, Instant exportedAt, int producerTotalLogCount, String fileSha256, List<StagedLog> logs)`. Each `StagedLog(UUID sourceLogId, String reviewState, String rawLogJson, String logSha256, List<String> attachmentFilenames)` preserves original UUID, nullable fields serialized unmodified semantically, and never invents attachment bytes. Any null or missing required value rejects; known nullable fields permit null. Local scoped IDs `(organizationId,clientId,engagementId,issuerNamespace)` **must be trusted from later server authorization**, never parsed from PLogIt JSON. All records are staged only; no route or production migration.

## Validation / completeness

- Top-level numeric positive `engagementId`, nonempty `engagementName`, RFC3339 offset `exportedAt`, integer nonnegative `totalLogCount` and array `logs`. No `schemaVersion` accepted. `totalLogCount >= logs.length` but excluded rows are unknown; `omittedLogCount=totalLogCount-logs.length` is not a list of missing log identities.
- Exported log `id` UUID unique in file, offset-bearing `createdAt`, `reviewState` APPROVED or EXPORTED, required arrays `tags` and `attachmentFilenames`. Known nullable strings and date-only start/due accept null; types checked even when optional. Unknown additive scalar metadata permitted but no nested/misrepresented attachment content claim.
- Enforce raw 1..2,000,000 bytes, 0..1000 selected logs, max 100 tags and 100 filenames per log, each filename nonempty <=255 and no slash, backslash, control or dot path. Strict UTF-8, duplicate keys and JSON syntax failures yield stable no-payload errors. `fileSha256` is SHA-256 over entire received file; `logSha256` over JudgeIt-serialized log JSON, **not a PLogIt attestation**. Local read-only staging is not persistence nor approved provenance chain.
- Cross-tenant replay, source collision and immutable journal belong to JR-067/068. No public auth import routes. Real end-to-end owner/product privacy, producer nullable/Jackson serialization samples and attachment integrity remain IN REVIEW under INT-001.

## Synthetic acceptance cases

`fixtures/plogit-multilog.json`: imported 2, producer total 4, omitted 2, source UUIDs unchanged, one filename lacking bytes. `fixtures/plogit-empty.json`: zero selected, zero total. `fixtures/session-07-parser-cases.json`: positive and hostile expectations, later JUnit must actually run. Negative categories malformed offset, nonstring field, duplicate source UUID/key, untrusted nested tags/attachments, truncated JSON, unsupported schemaVersion, attachment path and oversized bytes. Expected error code is a stable `LegacyParseException.code()`, not input echo.

## Decisions / rollback

Choose test-only offline adaptation and no exposed endpoint or production V2/V3 until owner signs issuer/retention/access. Revert Java/parser and fixture commits if policy changes, without touching production database. Review before enabling persistence on real data.
