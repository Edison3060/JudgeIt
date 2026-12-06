#!/usr/bin/env sh
set -eu
ROOT="$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)"
BUILD="$(mktemp -d)"
trap 'rm -rf "$BUILD"' EXIT HUP INT TERM
javac --release 21 -d "$BUILD" \
  "$ROOT/backend/src/main/java/io/muzoo/ssc/rescore/policy/AccessPolicy.java" \
  "$ROOT/backend/src/main/java/io/muzoo/ssc/rescore/policy/OwnershipPolicy.java" \
  "$ROOT/backend/src/main/java/io/muzoo/ssc/rescore/policy/OfflineAppHandoff.java" \
  "$ROOT/backend/src/test/java/io/muzoo/ssc/rescore/policy/PolicyTest.java" \
  "$ROOT/backend/src/test/java/io/muzoo/ssc/rescore/policy/OfflineAppHandoffTest.java"
java -cp "$BUILD" io.muzoo.ssc.rescore.policy.PolicyTest
java -cp "$BUILD" io.muzoo.ssc.rescore.policy.OfflineAppHandoffTest
