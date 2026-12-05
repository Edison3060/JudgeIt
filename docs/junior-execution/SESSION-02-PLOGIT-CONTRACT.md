# Consumer-owned provisional PLogIt legacy v0 contract (JR-012)

**Status: PROVISIONAL, not PLogIt approval.** `contracts/plogit-legacy-v0.schema.json` is a Draft 2020-12 consumer description of the real *unversioned* PLogIt export. The producer does not emit schemaVersion or a complete evidence bundle. Do not add those fields to claimed producer output.

The top-level engagement ID is a producer-local positive integer, unrelated to JudgeIt organization/client/engagement UUIDs. Trust JudgeIt server authorization for those local context values, not imported JSON. `totalLogCount` counts all logs in the producer engagement and can exceed `logs.length` because DRAFT/SUBMITTED/REJECTED are not serialized. `attachmentFilenames` supplies names only, never bytes or independent hashes.

**Fixture provenance:** `fixtures/plogit-empty.json` (zero included logs with nullable metadata), `fixtures/plogit-multilog.json` (two selected APPROVED/EXPORTED logs from four total, one filename and nullable text), both **synthetic and authored locally**. No actual serialized producer-generated payload was available. Fixture `53f2d3a5-2a98-45ca-9ce5-8c78b9b21100` is made-up and not customer evidence.

**Validation:** Draft 2020-12 schema checks basic shape and allows unknown additive fields. Format assertion can vary by validator, so the local parser must separately check UUIDs and timezone-aware dates. Byte/record limits, duplicates, attachment filenames, issuer namespace and permissions are additional consumer security checks. No arbitrary file access from attachment names. See `INTEGRATION-ASSUMPTIONS.md` INT-001.

**Exit not yet met:** This is a reviewable typed contract and synthetic fixtures. Upstream producer agreement, nullable behavior verification with actual exports, retention and privacy approval are outstanding. JR-012 remains IN REVIEW. Source: `https://json-schema.org/draft/2020-12` (checked 2026-11-06); producer Java class as listed in SESSION-02-BASELINE.md.
