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
