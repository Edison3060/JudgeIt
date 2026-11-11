# Session 07 CI, fixture and gate ledger

Created 2026-11-11T19:30:17.775Z, JR-064. All figures below must be updated with **observed** CI results before advancing the controller. Java21/Maven3.9+/PostgreSQL16, Python3.13 and Node22 CI configured in .github/workflows/phase-04-checks.yml. Existing Phase03 CI last known green on bf6b40a36d49 (28 JUnit/9 Vitest), not Session07 evidence.

- JR061 inventory, JR062 synthetic contract, JR063 parser implementation, JR064 positive test: no new observed Maven/CI runs yet. Positive expected multilog selected=2/total=4/omitted=2/filename-only and empty 0/0. Negative suite JR065 pending.
- Real producer samples, approved issuer/privacy/auth, authenticated HTTP/SQL import and actual browser/AV checks absent. Phase04 draft stacked PR intended, no merge or release.

- 2026-11-11T19:31:18.074Z, JR065 hostile test added (4 JUnit methods), expected safe code for offset/type/JSON duplicate/UUID collision/path/truncation/size, CI not yet observed; no DB state can change in offline parser.

- **Historical failed run 43087827326** on JR064 SHA 592ad5a: prior Python scripts succeeded but Maven compiler failed exit 1, wrong Jackson3 import `tools.jackson.core.JsonFactory` (no class), downstream frontend skipped. JR066 corrected import to `tools.jackson.core.json.JsonFactory` based on official Jackson3 Javadoc, unverified until next CI. JR065 run 43087995663 pending when correction committed; no false pass.

- Historical CI **43088245363**, JR066 executable SHA 6512034321d4: Maven 34 total JUnit, **1 failure** at LegacyPLogItParserHostileTest.java:40 (startDate:null replacement not in fixture; no InvalidPayload thrown), 33 passed. Positive parser 2/2 PASS. JR068 fixes test mutation; no downstream frontend on failed run. Corrected in JR068, next CI result pending. No erased history.

- 2026-11-11T19:39:26.325Z JR069 positive PostgreSQL16 synthetic tests (2 methods) added. Expected first/second same batch, one batch/two source rows, 2 omitted; different exportedAt creates second batch and reuses source UUID. Observed PG CI still pending; not real PLogIt-produced input or public HTTP.

- 2026-11-11T19:41:47.743Z JR070 hostile PG16 test authored (4 methods) for exact-file cross-scope replay, content conflict rollback, immutable SQL, concurrent same-file writes. Expected one batch/no duplicates and safe retry, observed CI pending. Ten JR checkpoints pushed but no producer acceptance. Phase04 PR and final validation outstanding.
