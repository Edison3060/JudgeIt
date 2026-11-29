start_recovery_drill() {
  umask 077
  recovery_work=$(mktemp -d)
  recovery_container=
  trap cleanup_recovery EXIT
  trap 'exit 1' INT TERM
  recovery_container=$(docker run --detach --network none \
    --env POSTGRES_HOST_AUTH_METHOD=trust postgres:16-alpine)
  for attempt in $(seq 1 45); do
    if docker exec "$recovery_container" pg_isready -h 127.0.0.1 -U postgres >/dev/null 2>&1; then
      docker exec "$recovery_container" psql --version
      return 0
    fi
    sleep 1
  done
  printf '%s\n' RECOVERY_SERVER_UNAVAILABLE >&2
  return 1
}

cleanup_recovery() {
  if [ -n "$recovery_container" ]; then
    docker rm -f -v "$recovery_container" >/dev/null
  fi
  rm -rf "$recovery_work"
}

query_recovery() {
  docker exec -i "$recovery_container" psql -X -qAt -v ON_ERROR_STOP=1 -U postgres -d "$@"
}

create_recovery_database() {
  docker exec "$recovery_container" createdb -U postgres "$1"
}

archive_recovery() {
  archive_path=$1
  shift
  docker exec "$recovery_container" pg_dump -U postgres -Fc "$@" drill_source > "$archive_path"
  sha256sum "$archive_path" > "$archive_path.sha256"
}

restore_recovery() {
  if ! sha256sum --check --status "$1.sha256"; then
    printf '%s\n' RECOVERY_ARCHIVE_DIGEST_MISMATCH >&2
    return 1
  fi
  if ! docker exec -i "$recovery_container" pg_restore -U postgres --dbname="$2" \
      --single-transaction --no-owner --no-privileges < "$1" > "$recovery_work/restore.log" 2>&1; then
    printf '%s\n' RECOVERY_RESTORE_FAILED >&2
    return 1
  fi
}

verify_recovery() {
  if ! query_recovery "$1" < "$root/scripts/session-22-recovery-snapshot.sql" > "$recovery_work/actual" ||
      ! cmp -s "$recovery_work/expected" "$recovery_work/actual"; then
    printf '%s\n' RECOVERY_SNAPSHOT_MISMATCH >&2
    return 1
  fi
}
