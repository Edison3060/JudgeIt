# JR-027 PostgreSQL16 / Flyway V1 bootstrap-only contract

**Authority:** Routine reversible engineering baseline DEC-2026-08 for Session03 JR-027–030. **Not** owner permission to define tenant/evidence/finding tables, retention or production schema. DB is JudgeIt-owned, standalone and receives no direct PLogIt/PatchIt writes.

## Typed SQL state

- Database: PostgreSQL 16. JDBC URL/user/password are required runtime environment variables. No H2 fallback, no cross-app grants. Flyway maintains its own `flyway_schema_history` table and validates all migrations on startup; no Hibernate DDL, baselineOnMigrate=false, cleanDisabled=true.
- Migration path: `backend/src/main/resources/db/migration/V1__bootstrap_marker.sql` (immutable and ordered). Table `judgeit_bootstrap` has `marker_id SMALLINT PRIMARY KEY CHECK(marker_id = 1)`, `schema_revision INTEGER NOT NULL CHECK(schema_revision = 1)`, `created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP`. Exactly one seeded row `(1,1)`. Primary key creates the sole table index. This is internal schema metadata and holds no log IDs, client grants, findings or evidence.
- Empty database first start: expected Flyway applied migration count = 1 and marker row count = 1, revision = 1. Second startup: migration count = 0, marker row unchanged, no duplicate rows. Neither application code nor manual SQL updates V1 after release. Future schema changes are V2+ forward-only scripts after owner signoff for any domain tables.
- Unknown revision/altered checksum: `Flyway.validate` or `Flyway.migrate` must reject before service readiness; must never invoke `repair` or `clean` automatically. Failed PostgreSQL migration transaction preserves V1 marker and prior committed rows; no application write route is enabled by that failed startup.
- `docker-compose.yml` postgres16 service is loopback-only for dev; production override removes DB port with Compose `!reset []`. No production migrations executed by this task. `docker compose config` must be tested on an available Docker runtime before phase merge.

## Synthetic positive/negative fixtures

- `fixtures/flyway-bootstrap-positive.json`: empty CI schema -> V1 once -> marker row + Flyway history -> second run 0 migrations. Actual CI test must query database, not merely parse fixture.
- `fixtures/flyway-bootstrap-invalid.json`: CI-only corrupt checksum and deliberate V2 failure -> startup validation failure and prior row unchanged. Fixtures do not authorize changing shared or production databases.

## Recovery and gates

Before deployment, take a verified backup and review forward migration/repair plan. In isolated disposable CI schemas, tests may create/alter synthetic tables; Flyway.clean remains disabled. Do not downgrade a migration silently. Original JR-031–035 will separately scope tenant/evidence/finding relations after policy sign-off. Phase02 PR stays draft until full 20 JRs and mandatory checks. Sources checked 2026-11-07: https://docs.spring.io/spring-boot/how-to/data-initialization.html and https://github.com/flyway/flyway/blob/main/documentation/Reference/Database%20Driver%20Reference/PostgreSQL%20Database.md .
