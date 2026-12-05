#!/usr/bin/env sh
set -eu
ROOT="$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)"
BUILD="$(mktemp -d)"
trap 'rm -rf "$BUILD"' EXIT HUP INT TERM
javac --release 21 -d "$BUILD" \
  "$ROOT/backend/src/main/java/io/muzoo/ssc/judgeit/policy/AccessPolicy.java" \
  "$ROOT/backend/src/main/java/io/muzoo/ssc/judgeit/policy/OwnershipPolicy.java" \
  "$ROOT/backend/src/main/java/io/muzoo/ssc/judgeit/policy/OfflineAppHandoff.java" \
  "$ROOT/backend/src/test/java/io/muzoo/ssc/judgeit/policy/PolicyTest.java" \
  "$ROOT/backend/src/test/java/io/muzoo/ssc/judgeit/policy/OfflineAppHandoffTest.java"
java -cp "$BUILD" io.muzoo.ssc.judgeit.policy.PolicyTest
java -cp "$BUILD" io.muzoo.ssc.judgeit.policy.OfflineAppHandoffTest
