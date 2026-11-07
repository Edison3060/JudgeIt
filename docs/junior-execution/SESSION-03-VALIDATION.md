# Session 03 verified test and acceptance record (JR-021–JR-030)

**Date:** 2026-11-07. **Repository:** `Edison3060/JudgeIt` exclusively. **Development branch:** `work/judgeit-phase-02`, stacked on unmerged `work/judgeit-phase-01` SHA `71e1d139a9766921039fca9f649b8e2fae7506d3`. **PR:** [#2](https://github.com/Edison3060/JudgeIt/pull/2) DRAFT targeting phase01, which itself has [draft PR #1](https://github.com/Edison3060/JudgeIt/pull/1) to main. **No merge or deployment**.

## Per-JR verified status

| JR | Status | Evidence checkpoint |
|---|---|---|
| JR-021 | DONE | Source/missing-prerequisite inventory, commit 03ff8ff |
| JR-022 | DONE | Java21/Boot4.1.2 technical contract and synthetic HTTP fixtures, commit 027fb10 |
| JR-023 | DONE | Spring Boot/JDBC/Security Maven build, run 42338607432, commit 54fb0ca |
| JR-024 | DONE | Actual Java version/context/health/private/POST tests, run 42338656530, commit c584865 |
| JR-025 | DONE | Missing DB startup and Maven JDK21 enforcement, run 42338701803, commit 48502b7 |
| JR-026 | DONE | Independent PG16 and Flyway prereq inventory, existing CI DB checked, commit f5e093d |
| JR-027 | DONE | Bootstrap-only PostgreSQL/Flyway typed contract, positive/hostile fixtures, commit c15bc81 |
| JR-028 | DONE | Immutable V1 internal-only marker migration, run 42338894501, commit 2bb83c6 |
| JR-029 | DONE | Real PostgreSQL16 table/index/history/repeat migration, run 42339034709, commit edb2d78 |
| JR-030 | DONE | Isolated negative revision/checksum/failed V2 transaction, run 42339104862, commit 9175a25; security follow-up 607bac5 |

## Actual execution (not simulated)

- Final code commit `607bac592b9a3e8faf668cd1df63764e99c8e6a2` GitHub Actions push [42339247689](https://github.com/Edison3060/JudgeIt/actions/runs/42339247689) and PR [42339252152](https://github.com/Edison3060/JudgeIt/actions/runs/42339252152): both **SUCCESS**. Runner ubuntu-24.04, PostgreSQL16-alpine service with ephemeral `judgeit_ci`, Temurin JDK 21.0.13, Maven 3.10.0, Flyway 12.4.0, Python 3.13. Maven invoked `mvn -B -ntp -f backend/pom.xml verify`, exit 0, `BUILD SUCCESS` and **10 JUnit methods, 0 failures/errors/skips**.
- `sh scripts/test-session-01.sh` exit 0, 37 policy and 16 provisional offline adapter assertions pass. `sh scripts/test-session-02.sh` exit 0, 14 Python unittest methods pass plus 2 JSON Schema definitions and 3 synthetic fixtures pass. This does **not** replace real PLogIt exporter tests.
- Positive expected/actual: empty PostgreSQL CI migrates V1 exactly once, `judgeit_bootstrap` has one row schema_revision 1 and one PK index, Flyway history shows one successful V1, repeat migration executes zero; database-backed health GET returns `200 {\"status\":\"UP\"}`, unknown/POST denied. `BootstrapHttpTest`, `FlywayBootstrapTest` passed on live CI database.
- Negative expected/actual: unreachable port 1 fails Spring startup under test bound; revision=99 fails PG CHECK; checksum tamper makes Flyway validate/migrate fail; V2 failed migration rolls back its test-only DDL and leaves V1 marker/history, confirmed by `FlywayFailureTest` and CI Flyway `Changes successfully rolled back` line. No public API writes were enabled. Default development Spring identity no longer instantiated; JUnit test for username `user` rejects it and latest job log has no generated-security-password line.

## Known limits and signoff gates

The working Postgres database belongs only to JudgeIt; V1 contains **no** tenant, source UUID, imported evidence, finding or retention records. No approved customer data model/role tenancy yet (DEC-2026-04/06), no real PLogIt export or PatchIt consumer tested, no live authentication/CSRF import routes, no external JSON interoperability, no non-synthetic user authorization. Local Java 21.0.12.1 found, local Maven/Docker/psql absent; Docker Compose config, backend container build, production DB schema, backup restore, full security scan and deployment **not tested**. Missing database test logs contain exception details internally; not an HTTP leak and not a production logging signoff.

Technical choice DEC-2026-08 is routine session engineering, not owner signing privacy or persistent finding schema. PR #2 is deliberately **DRAFT**, Phase02 only half complete, Phase01 PR #1 not accepted. No accepted security/release gates bypassed or production operations executed. For Session04, inspect live controller `control/session-state` before selecting JR031–040; continue exact phase02 branch and reconcile owner decisions before defining real domain entities. Verdict: **READY WITH PROVISIONAL INTEGRATION** for safe independent next-session engineering, **NOT READY** for phase merges, real data import or production.
