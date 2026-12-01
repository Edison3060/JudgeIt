# JudgeIt release handoff

Phase 12 [draft PR #12](https://github.com/Edison3060/JudgeIt/pull/12) stacks on Phase 11. The handoff and evidence for the final numbered increment are in [Session 24](../junior-execution/SESSION-24-RELEASE-GATES.md) and the [step register](../junior-execution/STEP-REGISTER.md). The CI workflow uses GitHub-hosted disposable PostgreSQL and a separate backend image smoke. The backend exposes a bootstrap health endpoint. The active security chain denies other routes. Flyway production runs V1 only. V2–V13 are isolated test migrations.

## Reproduce locally

From the repository root at the candidate commit, use Java 21, Maven 3.9, Node 22, Python 3.13 with `venv`, Docker and Chrome or Chromium. Create a new PostgreSQL 16 instance solely for this test at `127.0.0.1:5432/judgeit_ci`. Set `SPRING_DATASOURCE_URL` to `jdbc:postgresql://127.0.0.1:5432/judgeit_ci`. Set `SPRING_DATASOURCE_USERNAME` and `SPRING_DATASOURCE_PASSWORD` to that instance’s disposable credentials. The existing persistence tests require `JUDGEIT_EPHEMERAL_SCHEMA_TESTS=true` and `GITHUB_ACTIONS=true`. GitHub supplies the latter in CI. Set it locally only after verifying that the connection targets the newly created disposable instance. Run:

```sh
python3 -m venv .venv-judgeit-checks
. .venv-judgeit-checks/bin/activate
python3 -m pip install --disable-pip-version-check jsonschema==4.26.0
mvn -B -ntp -f backend/pom.xml verify
node --test tests/session24/release-handoff.test.mjs
npm --prefix frontend ci --no-audit --no-fund
npm --prefix frontend run lint
npm --prefix frontend test
npm --prefix frontend run build
sh scripts/test-session-09-browser.sh
node frontend/browser-fixtures/run-session-22.mjs "$(command -v google-chrome || command -v chromium)"
sh scripts/test-session-22-recovery.sh
python3 scripts/test-session-23-handoffs.py
docker build --tag judgeit-backend:ci backend
sh scripts/test-session-24-runtime.sh judgeit-backend:ci
```

The backend smoke expects `RUNTIME_BOOTSTRAP_OK` and `RUNTIME_DATABASE_FAILURE_CLOSED`. It starts synthetic containers with only a loopback HTTP port. The browser tests use synthetic data and the recovery drill works on a disposable database. For a local Trivy filesystem scan, run `mvn -B -ntp -f backend/pom.xml dependency:resolve` first so the scanner can reuse resolved Maven metadata. The [Phase 12 workflow](../../.github/workflows/phase-12-checks.yml) specifies the full CI command list and pinned scanner inputs. Reproduce scanner output in an approved environment. The frontend uses a committed npm lockfile with registry integrity records. Keep the lockfile in sync with package changes.

## Evidence and ownership

- PLogIt and JudgeIt owners attach privacy-approved evidence from an authorized disposable producer engagement and show trusted, protected import with preserved UUIDs and provenance. The legacy PLogIt payload is unversioned and contains attachment filenames only.
- PatchIt and JudgeIt owners approve the native `judgeit-remediation/1` contract and record durable staging of the exact identifiers, assets, CVSS vector and SLA. The synthetic `judgeit-remediation/0` projection exercises compatibility.
- Privacy signs off classification, artifact retention, and authorized access. Operations records the approved private HTTPS environment, verified certificates and server identity, configured secret names, successful recovery, and fail-closed startup. Supply proof references without secrets or customer evidence.
- Repository and release reviewers verify exact candidate CI results and each independent approval directly in its owning system. Phase 11 acceptance and an independent security review precede any release decision.

Use the [synthetic handoff](../../contracts/fixtures/session-24/release-handoff-synthetic.json) to rehearse the evidence format:

```sh
node scripts/check-release-handoff.mjs contracts/fixtures/session-24/release-handoff-synthetic.json 33d6be55cf2ebe65ecca99dc15d0b456b8864925
```

The example should exit 1 with `BLOCKED` and stable missing-evidence codes. Use the current candidate SHA from GitHub and replace the example data with verified references when preparing a real review packet. An apparently complete packet returns `REVIEW_REQUIRED` and exit 3. This is an offline completeness check. It cannot authenticate references, approve a release or deploy anything.

## Recovery and next work

Leave Phase 12 in draft until the required evidence is verified. Verify candidate-specific CI and record it in the handoff. The [December 1 stacked PR run](https://github.com/Edison3060/JudgeIt/actions/runs/46587597282) passed backend, frontend, Semgrep, both Trivy scans and the Docker loopback probe. The next release checkpoint requires approved private HTTPS staging and the evidence listed above. The loopback probe establishes bootstrap health and denial behavior in CI. The [recovery drill](recovery-drill.md) describes the isolated check and Operations-owned rollback. If a live migration fails, freeze writes and validate Flyway history. Use a separate restore environment and verify the journal before an approved cutover. Preserve source UUIDs and hashes throughout.
