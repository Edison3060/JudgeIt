#!/bin/sh
set -eu

root=$(CDPATH='' cd -- "$(dirname -- "$0")/.." && pwd)
. "$root/scripts/session-22-recovery-lib.sh"

start_recovery_drill
create_recovery_database drill_source
create_recovery_database drill_target
migrations="$root/backend/src/test/resources/db"
query_recovery drill_source < "$migrations/migration-provisional/V2__ci_domain_model.sql"
query_recovery drill_source < "$migrations/migration-session07/V3__ci_import_journal.sql"
query_recovery drill_source < "$root/scripts/session-22-recovery-fixture.sql"
query_recovery drill_source < "$root/scripts/session-22-recovery-snapshot.sql" > "$recovery_work/expected"
test "$(wc -l < "$recovery_work/expected")" -eq 1

archive="$recovery_work/evidence.dump"
archive_recovery "$archive"
restore_recovery "$archive" drill_target
verify_recovery drill_target
printf '%s\n' RECOVERY_FIXTURE_RESTORED

query_recovery drill_target <<'SQL'
DO $check$
BEGIN
    UPDATE ci_import_batches SET omitted_count = 1;
    RAISE EXCEPTION 'Import journal mutation unexpectedly succeeded';
EXCEPTION WHEN check_violation THEN
    IF SQLERRM <> 'IMMUTABLE_SOURCE_LOG' THEN
        RAISE;
    END IF;
END;
$check$;
SQL
verify_recovery drill_target
printf '%s\n' RECOVERY_JOURNAL_IMMUTABLE

create_recovery_database drill_conflict
query_recovery drill_conflict -c 'CREATE TABLE z_drill_report_snapshots (marker integer); INSERT INTO z_drill_report_snapshots VALUES (22)'
if restore_recovery "$archive" drill_conflict 2>"$recovery_work/error"; then
  exit 1
fi
grep -qx RECOVERY_RESTORE_FAILED "$recovery_work/error"
test "$(query_recovery drill_conflict -c 'SELECT marker FROM z_drill_report_snapshots')" = 22
test "$(query_recovery drill_conflict -c "SELECT count(*) FROM pg_tables WHERE schemaname = 'public'")" = 1
printf '%s\n' RECOVERY_TRANSACTION_ROLLED_BACK

create_recovery_database drill_incomplete
incomplete="$recovery_work/incomplete.dump"
archive_recovery "$incomplete" --exclude-table-data=public.ci_import_batch_sources
restore_recovery "$incomplete" drill_incomplete
if verify_recovery drill_incomplete 2>"$recovery_work/error"; then
  exit 1
fi
grep -qx RECOVERY_SNAPSHOT_MISMATCH "$recovery_work/error"
verify_recovery drill_target
printf '%s\n' RECOVERY_INCOMPLETE_JOURNAL_REJECTED

create_recovery_database drill_bad_digest
printf '%s\n' invalid >> "$archive"
if restore_recovery "$archive" drill_bad_digest 2>"$recovery_work/error"; then
  exit 1
fi
grep -qx RECOVERY_ARCHIVE_DIGEST_MISMATCH "$recovery_work/error"
test "$(query_recovery drill_bad_digest -c "SELECT count(*) FROM pg_tables WHERE schemaname = 'public'")" = 0
printf '%s\n' RECOVERY_BAD_DIGEST_REJECTED
