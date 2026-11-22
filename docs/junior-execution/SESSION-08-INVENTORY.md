# Session 08 upload prerequisites

JR-071 inventory reviewed on phase 04 baseline `dcd5a9f781bf53dc05a3628f6fc9fec00e629ed6`. The original Phase 04 roadmap, suite handoff contract and JudgeIt product specification require scoped, bounded ingest of the legacy PLogIt export and visible completeness caveats.

| Source | Observed baseline |
|---|---|
| `LegacyPLogItParser` and `plogit-multilog.json` | Bounded UTF-8 JSON and depth 32. Source UUIDs retained. File names are metadata and attachment bytes are absent. |
| `ImportService`, `ImportRepository`, Flyway V1 + test V2/V3 | Transactional journal in disposable CI schemas. Private upload is absent. |
| `TenantGuard`, `AccessPolicy`, `SessionMutationGate` | Explicit server-resolved tenant/client/engagement checks, provisional role policy, session/CSRF and streaming request limits exist in Java. |
| `BootstrapSecurity`, web package and storage inventory | Health-only Spring security. No registered import controller or attachment storage module. |

The owner resolves role, tenant, issuer binding, privacy and retention decisions DEC-2026-04/06 and authorizes real evidence. An authorized producer operator must provide real empty, multilog, nullable and re-export artifacts. Release owners review ingress limits, scanner evidence and migration/restore. Builder Lead owns synthetic checks only.
