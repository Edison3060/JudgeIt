# Rescore backend bootstrap (Phase 02, Session 03)

This is a **minimal** Java 21 / Spring Boot 4.1.2 service with a PostgreSQL 16, Rescore-only Flyway schema marker. No source evidence import, finding model, account/login API or production approval exists yet. All unknown routes are denied. The only anonymous endpoint is `GET /api/health`, which performs a database query and returns `{"status":"UP"}` or a bounded `DOWN`/503 response.

## Run and check

Use an isolated Rescore-only PostgreSQL database. Set environment variables `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`. `mvn -B -ntp -f backend/pom.xml verify` runs Java21 JUnit tests, including real SQL integration cases when ephemeral PostgreSQL is reachable; CI starts its own PostgreSQL16 service and also runs historical Phase01 policy/contract suites. `mvn -B -ntp -f backend/pom.xml package` creates the service JAR. Backend can be built into a non-root Docker image through `backend/Dockerfile`. Do not claim local Docker execution where Docker is absent.

## Schema, ownership and recovery

Flyway `V1__bootstrap_marker.sql` owns only internal table `rescore_bootstrap` with one fixed row; Flyway owns its `flyway_schema_history`. Primary-key index is created with V1. Imported Research source UUIDs, tenant relationships and auditor findings are **not** modeled here until approved JR-031–035. Never edit applied V1 in place; future schemas use forward-only V2+ after acceptance. `clean` and `baseline-on-migrate` are disabled; no runtime Hibernate schema update. Startup must fail on missing DB or failed validation. For a failed production migration, stop writes and restore from a verified backup or plan reviewed forward repair. Only disposable CI test schemas may be altered by test cases; production repair/deployment requires separate authorization. This repository must not connect directly to Research or Resolve databases.

Phase02 is stacked on Phase01 draft PR #1, not merged into main. App privacy, retention, tenancy and output contract are still under review. See `docs/junior-execution/SESSION-03-FLYWAY-CONTRACT.md`, `DECISIONS.md`, `SESSION-HANDOFF.md`.
