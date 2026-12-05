# JR-022 Java 21 / Spring Boot 4.1.2 bootstrap contract

**Status:** routine reversible engineering contract authorized for Session03 by Builder Lead playbook; **not** approval for tenant, evidence, retention, release or domain persistence. Java package root `io.muzoo.ssc.judgeit`.

## Runtime and dependencies

- Maven parent `org.springframework.boot:spring-boot-starter-parent:4.1.2`, Java release 21, backend artifact `io.muzoo.ssc:judgeit-backend:0.1.0-SNAPSHOT`, JAR.
- Minimal starters: Web MVC, Security (default deny), JDBC, Actuator or explicit database health, Flyway, PostgreSQL driver, JUnit Jupiter test. No Lombok, ORM domain entities, Jackson consumer HTTP importer or real evidence tables. All version-managed by Spring parent except JDK.
- Entry `JudgeItApplication` with safe startup log (build/java runtime versions via CI). DB credentials via environment, never hardcoded. Local/CI synthetic DB only. No silent in-memory DB fallback.
- `GET /api/health` returns exactly JSON `{"status":"UP"}` and HTTP 200 only when a live database query succeeds; DB outage => HTTP 503 and `{"status":"DOWN"}`, no URL/driver internals. Only this route anonymously accessible; unknown paths/POST denied (403) and no stack traces. Health check must not access application evidence.
- Secure defaults: fail closed when PostgreSQL absent, no runtime schema mutation by Hibernate, Flyway migration validation on startup, clean disabled, max connections bounded, HTTP error stack/message hidden, no production data/sessions.

## Acceptance fixtures and tests

- `fixtures/bootstrap-health-ok.json`: synthetic expected request/200/UP; isolated CI PostgreSQL 16 available.
- `fixtures/bootstrap-denied.json`: synthetic request for unknown API and expected 403 with no internals; use no customer tokens.
- Maven positive: `mvn -B -ntp -f backend/pom.xml test` in GitHub Actions Java21 with ephemeral PostgreSQL16; assert Java runtime 21, Spring context, DB status and HTTP route; `mvn package` produces JAR.
- Negative: launch with missing/inaccessible DB, expect bounded failing startup without returning a working API; bad Java runtime must fail Maven enforcer compiler compatibility (JDK21 release), not be silently accepted. CI should capture exit code and scrub secrets.

## Exit limitations and rollback

No owner-signed domain schema or real integration is required to compile the skeleton; Phase02 full acceptance/merge is NOT met until original JR-031–040 and policy decisions are completed. If app bootstrap fails, revert source/config commits; do not delete any real database. A newer supported Boot update requires rerun CI+security scan before release.

**Primary sources checked 2026-11-07:** https://spring.io/blog/2026/10/23/spring-boot-4-1-2-available-now/ ; https://docs.spring.io/spring-boot/system-requirements.html ; https://docs.spring.io/spring-boot/reference/using/build-systems.html ; https://docs.spring.io/spring-boot/tutorial/first-application/ .
