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
