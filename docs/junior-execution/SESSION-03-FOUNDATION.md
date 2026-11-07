# Session 03 foundation source inventory and contract (JR-021 and JR-026)

**Date:** 2026-11-07. **Controller:** Session 03, JR-021–JR-030 only. **Branch:** `work/judgeit-phase-02`, stacked directly on unmerged `work/judgeit-phase-01` at `71e1d139a9766921039fca9f649b8e2fae7506d3`. PR #1 draft/unmerged. The original Phase02 roadmap is the acceptance authority.

## Actual JR-021 bootstrap prerequisites

- Existing source: `backend/src/main/java/io/muzoo/ssc/judgeit/policy/{AccessPolicy,OfflineAppHandoff,OwnershipPolicy}.java`, JDK-only synthetic tests under `backend/src/test/.../policy`, scripts for Session01/02 and isolated Python offline validator. These are **not** Spring Boot runtime tests.
- Missing at inventory: `backend/pom.xml`, `JudgeItApplication.java`, Spring context, health API, authenticated requests, Maven wrapper, service Dockerfile, DB migrations and SQL tests. Root Compose has standalone `db` postgres:16-alpine with JudgeIt-only credentials, loopback host port, and a backend app-profile placeholder pointing at missing Dockerfile.
- Java package root `io.muzoo.ssc.judgeit` per roadmap; Java 21. Official Spring Boot 4.1.2 is compatible with Java 21 (checked official sources 2026-11-07). Source PLogIt uses Boot 4.1.1 but JudgeIt owns its own dependencies. Use 4.1.2 (still OSS supported), rather than obsolete 3.5.16 in July build plan. Re-evaluate dependency scanners before merge.
- Owner: JudgeIt backend maintainer can decide a reversible bootstrapping dependency baseline; the product/privacy owner retains DEC-2026-04 and DEC-2026-06 authority over real evidence retention, tenancy and persistent domain tables. No customer evidence or unapproved domain schema allowed in this session.
- Local tooling observed: `java -version` -> OpenJDK 21.0.12.1; `python3 --version` -> 3.13.5; `command -v mvn`, `docker`, `psql` -> exit 1. Repository Git fetch over shell fails DNS; GitHub connector is available. CI with Maven and ephemeral PostgreSQL must provide real integration evidence.

## Expected next two groups

JR-022–025: build reproducible Maven Java21 application, isolated public health only and server-denied unknown routes, context/negative startup tests with ephemeral DB. JR-026–030: dedicated PostgreSQL16 and Flyway versioned bootstrap-only metadata migration with immutable SQL, startup validation, checksum mismatch and failed transactional migration probes. **No evidence/finding/source-log domain schema** until JR-031–035 and policy approval.

## Acceptance and rollback boundaries

Never mark product policy approved by CI. No production deployment or data processing. Rollback of bootstrap code is a Git revert on stacked branch; migration scripts are immutable after release, rollback in a fresh dev database is drop/recreate only with explicit environment authorization, production requires forward repair/backups and a separate approval. No destructive automated Flyway clean. Observed CI results are recorded per-JR; no assumed CI success.

## JR-026 PostgreSQL and Flyway prerequisite inventory (2026-11-07)

- `docker-compose.yml` defines one JudgeIt-owned `db` service, image `postgres:16-alpine`, `POSTGRES_DB/USER/PASSWORD` env variables, named `pgdata` volume, `pg_isready` health and loopback host port `127.0.0.1:5432:5432`. `docker-compose.prod.yml` clears that binding with `ports: !reset []`. No cross-app DB joins or user credentials shared.
- `backend/pom.xml` now includes `spring-boot-starter-jdbc`, `spring-boot-starter-flyway`, `org.flywaydb:flyway-database-postgresql` and PostgreSQL JDBC runtime driver; `application.yml` has env-only DataSource, `spring.flyway.validate-on-migrate=true`, `clean-disabled=true`, `baseline-on-migrate=false`, no automatic SQL/JPA DDL. There is **no migration file at inventory**, so no domain tables exist.
- Local `docker`/`psql` missing; cannot execute `docker compose config` or real PostgreSQL SQL locally. GitHub Actions run 42338607432 succeeded with service postgres:16-alpine, Maven `verify` and Phase01 regressions; run 42338656530 succeeded after positive JUnit health assertions. These confirm transient CI DB connectivity, not persistent schema changes or production behavior.
- Decision owner: JudgeIt backend maintainer can introduce a standalone internal schema-version marker and Flyway history in **ephemeral CI only**; separate owner approval is required for actual evidence/finding relationships, retention and tenant namespace (DEC-2026-04/06). No external producer data or real customer evidence is used.
- Missing before JR-027: typed V1 SQL contract, repeat-run invariants, checksum mismatch and transactional error tests. PostgreSQL16 supported through 2028 per suite research; Flyway Postgres database-specific plugin required per https://docs.spring.io/spring-boot/how-to/data-initialization.html (checked 2026-11-07).
