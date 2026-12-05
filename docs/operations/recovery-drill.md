# JudgeIt recovery drill

This contract applies to synthetic fixtures in an isolated PostgreSQL 16 server. The drill creates separate source and target databases inside a disposable container with networking disabled. It records a custom-format logical archive in a private temporary directory, verifies SHA-256 and validates the restored rows before emitting a success marker. The expected data is derived from the seeded fixture and compared before and after restore. The app remains disconnected throughout.

| Check | Expected outcome |
|---|---|
| Valid archive | Exact tenant, engagement, original source UUID, scoped finding link and immutable journal fields match the source. A fixture-only report revision and digest survive. |
| Restore execution fails | PostgreSQL rolls back the restore transaction. The target retains its prior objects and forensic logs remain access controlled. |
| Valid archive with incomplete journal | Independent source/journal validation fails and the target stays offline. |
| Archive digest mismatch | The script rejects before invoking the restore command. |

## Run the synthetic drill

From the repository root, run `sh scripts/test-session-22-recovery.sh` with Docker and SHA-256 utilities available. The script creates and removes its own PostgreSQL container and databases. A passing run returns exit code zero and reports successful restore, journal immutability, rollback on conflict, incomplete journal rejection and archive checksum rejection. Other outcomes fail the drill.

## Recovery and release review

Operations must approve backup ownership, backup cadence, RPO/RTO, restore privileges, key recovery, environment separation and a timed staging restore before connecting service traffic. Privacy must approve classification, encryption, backup retention, expiration, legal hold and redaction. The synthetic drill stores its artifacts only for the run. Handle real backups as sensitive evidence. Keep diagnostic output to non-sensitive outcomes and use named roles and protected storage in any approved staging design. Keep immutable source identifiers, hashes and audit rows intact. Privacy-approved redaction applies to disclosure copies and requires auditable tracking.

On a failed Flyway migration, freeze application writes and validate Flyway history and checksums. For transactional failures verify that both object and history state rolled back. For a committed incompatible migration, isolate the failed instance, restore the last verified snapshot into a separate environment and review the state before cutover. Running older binaries requires verified schema compatibility. Approval for a corrective migration, replay or cutover belongs to Operations and the release reviewer.

Production currently ships only bootstrap migration V1. This drill reuses test-only V2/V3 and a synthetic report snapshot table to exercise backup mechanics. A durable report store and production audit retention policy still need approval and implementation.

Reference checked 2026-11-29. [PostgreSQL 16 pg_restore](https://www.postgresql.org/docs/16/app-pgrestore.html).
