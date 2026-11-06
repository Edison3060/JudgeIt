# JudgeIt

**Status (2026-11-06): planning/infrastructure scaffolding plus a narrow Java 21 domain-policy slice.** The Session 01 `AccessPolicy` and `OwnershipPolicy` classes and the provisional `OfflineAppHandoff` adapter have a synthetic JDK test runner. There is still **no runnable Spring Boot server, React frontend, database migration, CI workflow or deployed application**. Domain tests do not prove HTTP authorization, CSRF, database persistence or live inter-application isolation.

This repository is the independent **JudgeIt application** in the RES suite. It is intentionally separate from the master planning repository and the other application codebases. Each app owns its own database, and the approved baseline exchanges JSON **offline and one-way**.

## Session 01 policy smoke test

With a Java 21 JDK installed, run `sh scripts/test-session-01.sh` from the repository root. The script compiles the isolated policy classes and synthetic fixtures in a temporary directory; it does not start a server, use customer data or connect to PostgreSQL. The 2026-11-06 local run passed 37 domain policy assertions and 16 provisional offline-adapter assertions. See [Session 01 contracts](docs/junior-execution/SESSION-01-CONTRACTS.md), [provisional external-app assumptions](docs/junior-execution/EXTERNAL-APP-ASSUMPTIONS.md) and [handoff](docs/junior-execution/SESSION-HANDOFF.md) for remaining integration acceptance gates.

## Start here

1. Read [local planning guide](planning/README.md) and the [full 240-task Junior roadmap](planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/README.md).
2. Review the [current suite research](planning/RES-application-plan/Suite%20-%20Research%20Refresh%202026-11-02.md), the [master specification](planning/RES-application-plan/Suite%20-%20Master%20Spec.md), and [unresolved scoping choices](planning/RES-application-plan/Suite%20-%20To%20Be%20Scoped.md).
3. Read the application's Product Spec, Build Plan, HANDOFF, rules and complete Junior roadmap before writing code.
4. Develop locally on a Git branch and record evidence for JR-001–JR-240. **Do not push or deploy unless the owner explicitly authorizes it.**

The root `Caddyfile` and `docker-compose*.yml` are **unverified scaffolding**, not a functioning application. The archived July-era README remains available under `planning/RES-application-plan/JudgeIt Workspace/JudgeIt/README.md`; its references to existing CI and environment templates are historical and should not be treated as files proven to exist here.
