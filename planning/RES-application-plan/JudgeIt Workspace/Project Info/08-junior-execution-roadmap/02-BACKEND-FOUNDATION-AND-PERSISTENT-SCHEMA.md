# Phase 02 — Backend foundation and persistent schema

**Prerequisite:** Phase 01 signed off. **Exit gate:** Create a health-checked, migration-controlled backend with isolated domain ownership.

**Important:** JudgeIt currently has planning docs and limited Compose/Caddy scaffolding, **no backend/frontend application source**. All below are future work. Paths labeled proposed do not exist yet; settle product/contract decisions before implementing them.

### JR-021 — Confirm Java project bootstrap prerequisites

- **Where:** `JudgeIt Workspace/JudgeIt/backend/pom.xml and proposed backend/src/main/java/io/muzoo/ssc/judgeit/JudgeItApplication.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `JudgeIt Workspace/JudgeIt/backend/pom.xml and proposed backend/src/main/java/io/muzoo/ssc/judgeit/JudgeItApplication.java`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not let compilation alone count as backend readiness or invent unresolved data models.

### JR-022 — Specify Java project bootstrap contract

- **Where:** `JudgeIt Workspace/JudgeIt/backend/pom.xml and proposed backend/src/main/java/io/muzoo/ssc/judgeit/JudgeItApplication.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: Use owner-approved supported Java and Spring Boot versions; Java package root io.muzoo.ssc.judgeit. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not let compilation alone count as backend readiness or invent unresolved data models.

### JR-023 — Implement Java project bootstrap slice

- **Where:** `JudgeIt Workspace/JudgeIt/backend/pom.xml and proposed backend/src/main/java/io/muzoo/ssc/judgeit/JudgeItApplication.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `JudgeIt Workspace/JudgeIt/backend/pom.xml and proposed backend/src/main/java/io/muzoo/ssc/judgeit/JudgeItApplication.java` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not let compilation alone count as backend readiness or invent unresolved data models.

### JR-024 — Demonstrate Java project bootstrap valid flow

- **Where:** `JudgeIt Workspace/JudgeIt/backend/pom.xml and proposed backend/src/main/java/io/muzoo/ssc/judgeit/JudgeItApplication.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: mvn test starts context and reports runtime versions in isolated environment. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not let compilation alone count as backend readiness or invent unresolved data models.

### JR-025 — Reject Java project bootstrap hostile or failure flow

- **Where:** `JudgeIt Workspace/JudgeIt/backend/pom.xml and proposed backend/src/main/java/io/muzoo/ssc/judgeit/JudgeItApplication.java` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: Missing database or incompatible JDK fails safely with bounded startup diagnostics. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not let compilation alone count as backend readiness or invent unresolved data models.

### JR-026 — Confirm PostgreSQL and Flyway prerequisites

- **Where:** `JudgeIt Workspace/JudgeIt/docker-compose.yml and proposed backend/src/main/resources/db/migration` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `JudgeIt Workspace/JudgeIt/docker-compose.yml and proposed backend/src/main/resources/db/migration`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not let compilation alone count as backend readiness or invent unresolved data models.

### JR-027 — Specify PostgreSQL and Flyway contract

- **Where:** `JudgeIt Workspace/JudgeIt/docker-compose.yml and proposed backend/src/main/resources/db/migration` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: Use JudgeIt-owned PostgreSQL DB, immutable ordered migrations, no auto destructive schema generation. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not let compilation alone count as backend readiness or invent unresolved data models.

### JR-028 — Implement PostgreSQL and Flyway slice

- **Where:** `JudgeIt Workspace/JudgeIt/docker-compose.yml and proposed backend/src/main/resources/db/migration` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `JudgeIt Workspace/JudgeIt/docker-compose.yml and proposed backend/src/main/resources/db/migration` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not let compilation alone count as backend readiness or invent unresolved data models.

### JR-029 — Demonstrate PostgreSQL and Flyway valid flow

- **Where:** `JudgeIt Workspace/JudgeIt/docker-compose.yml and proposed backend/src/main/resources/db/migration` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: Empty PostgreSQL migrates and required tables/indexes appear exactly once. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not let compilation alone count as backend readiness or invent unresolved data models.

### JR-030 — Reject PostgreSQL and Flyway hostile or failure flow

- **Where:** `JudgeIt Workspace/JudgeIt/docker-compose.yml and proposed backend/src/main/resources/db/migration` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: Unsupported schema revision and failed migration block writes without destroying prior rows. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not let compilation alone count as backend readiness or invent unresolved data models.

### JR-031 — Confirm Evidence and finding data model prerequisites

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain and backend/src/main/resources/db/migration` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain and backend/src/main/resources/db/migration`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not let compilation alone count as backend readiness or invent unresolved data models.

### JR-032 — Specify Evidence and finding data model contract

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain and backend/src/main/resources/db/migration` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: Separate imported immutable source evidence, SourceLog UUID and auditor-owned Finding UUID with tenant/source namespace. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not let compilation alone count as backend readiness or invent unresolved data models.

### JR-033 — Implement Evidence and finding data model slice

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain and backend/src/main/resources/db/migration` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain and backend/src/main/resources/db/migration` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not let compilation alone count as backend readiness or invent unresolved data models.

### JR-034 — Demonstrate Evidence and finding data model valid flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain and backend/src/main/resources/db/migration` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: Persist valid engagement/source log/finding relationships and re-query original IDs. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not let compilation alone count as backend readiness or invent unresolved data models.

### JR-035 — Reject Evidence and finding data model hostile or failure flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/domain and backend/src/main/resources/db/migration` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: Orphan source reference, duplicate compound import key and cross-tenant FK refused. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not let compilation alone count as backend readiness or invent unresolved data models.

### JR-036 — Confirm API and error conventions prerequisites

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/web/dto and web/exception` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `proposed backend/src/main/java/io/muzoo/ssc/judgeit/web/dto and web/exception`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not let compilation alone count as backend readiness or invent unresolved data models.

### JR-037 — Specify API and error conventions contract

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/web/dto and web/exception` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: Versioned REST envelopes, validation, bounded pagination, 400/401/403/404/409/422 policy and safe errors. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not let compilation alone count as backend readiness or invent unresolved data models.

### JR-038 — Implement API and error conventions slice

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/web/dto and web/exception` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `proposed backend/src/main/java/io/muzoo/ssc/judgeit/web/dto and web/exception` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not let compilation alone count as backend readiness or invent unresolved data models.

### JR-039 — Demonstrate API and error conventions valid flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/web/dto and web/exception` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: OpenAPI/DTO fixtures round-trip and an HTTP health endpoint reflects startup state. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not let compilation alone count as backend readiness or invent unresolved data models.

### JR-040 — Reject API and error conventions hostile or failure flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/web/dto and web/exception` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: Oversized input, unknown enum and stack-trace disclosure fail validation. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** Do not let compilation alone count as backend readiness or invent unresolved data models.

## Phase exit and rollback

Create a health-checked, migration-controlled backend with isolated domain ownership. Re-run affected prior phase tests; write an approved handoff with schema changes, failure cases and recovery path. Do not bypass a pending decision by guessing.
