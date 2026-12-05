#!/bin/sh
set -eu

image=${1:?pass the JudgeIt image under test}
network=
database=
backend=
work=$(mktemp -d)

cleanup() {
  for container in "$backend" "$database"; do
    if [ -n "$container" ]; then
      docker rm -f -v "$container" >/dev/null || true
    fi
  done
  if [ -n "$network" ]; then
    docker network rm "$network" >/dev/null || true
  fi
  rm -rf "$work"
}

fail() {
  printf '%s\n' "$1" >&2
  exit 1
}

trap cleanup EXIT
trap 'exit 1' INT TERM

test "$(docker image inspect --format '{{.Config.User}}' "$image")" = 10001:10001 ||
  fail RUNTIME_USER_NOT_VERIFIED

network=$(docker network create "judgeit-runtime-$(basename "$work")")
database=$(docker run --detach --network "$network" --network-alias db \
  --env POSTGRES_DB=judgeit_ci --env POSTGRES_USER=judgeit_ci \
  --env POSTGRES_PASSWORD=synthetic-ci-only \
  postgres:16-alpine@sha256:721873c34ceb9f8d8fc265984940dc982404c105f19ad51be9fdc5970a6080ea)

for attempt in $(seq 1 30); do
  if docker exec "$database" pg_isready -h 127.0.0.1 -U judgeit_ci -d judgeit_ci >/dev/null 2>&1; then
    break
  fi
  test "$attempt" -lt 30 || fail RUNTIME_DATABASE_NOT_READY
  sleep 1
done

backend=$(docker run --detach --network "$network" --publish 127.0.0.1::8080 \
  --env SPRING_DATASOURCE_URL=jdbc:postgresql://db:5432/judgeit_ci \
  --env SPRING_DATASOURCE_USERNAME=judgeit_ci \
  --env SPRING_DATASOURCE_PASSWORD=synthetic-ci-only "$image")
endpoint="http://$(docker port "$backend" 8080/tcp)/api"
case "$endpoint" in
  http://127.0.0.1:*/api) ;;
  *) fail RUNTIME_BINDING_NOT_LOCAL ;;
esac

for attempt in $(seq 1 45); do
  if curl --fail --silent --max-time 3 --output "$work/health" "$endpoint/health"; then
    break
  fi
  test "$attempt" -lt 45 || fail RUNTIME_BOOTSTRAP_NOT_READY
  sleep 1
done
test "$(cat "$work/health")" = '{"status":"UP"}' || fail RUNTIME_UNEXPECTED_HEALTH
status=$(curl --silent --max-time 5 --output "$work/denial" --write-out '%{http_code}' "$endpoint/private")
test "$status" = 403 || fail RUNTIME_PRIVATE_ROUTE_NOT_DENIED
printf '%s\n' RUNTIME_BOOTSTRAP_OK

docker stop "$database" >/dev/null
status=$(curl --silent --max-time 8 --output "$work/health" --write-out '%{http_code}' "$endpoint/health")
test "$status" = 503 || fail RUNTIME_DATABASE_FAILURE_NOT_CLOSED
test "$(cat "$work/health")" = '{"status":"DOWN"}' || fail RUNTIME_UNEXPECTED_HEALTH
printf '%s\n' RUNTIME_DATABASE_FAILURE_CLOSED
