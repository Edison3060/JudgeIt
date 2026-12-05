# Session 08 upload prerequisites

JR-071 inventory reviewed on phase 04 baseline `dcd5a9f781bf53dc05a3628f6fc9fec00e629ed6`. The original Phase 04 roadmap, suite handoff contract and JudgeIt product specification require scoped, bounded ingest of the legacy PLogIt export and visible completeness caveats.

| Source | Observed baseline |
|---|---|
| `LegacyPLogItParser` and `plogit-multilog.json` | Bounded UTF-8 JSON and depth 32. Source UUIDs retained. File names are metadata and attachment bytes are absent. |
| `ImportService`, `ImportRepository`, Flyway V1 + test V2/V3 | Transactional journal in disposable CI schemas. Private upload is absent. |
| `TenantGuard`, `AccessPolicy`, `SessionMutationGate` | Explicit server-resolved tenant/client/engagement checks, provisional role policy, session/CSRF and streaming request limits exist in Java. |
| `BootstrapSecurity`, web package and storage inventory | Health-only Spring security. No registered import controller or attachment storage module. |

The owner resolves role, tenant, issuer binding, privacy and retention decisions DEC-2026-04/06 and authorizes real evidence. An authorized producer operator must provide real empty, multilog, nullable and re-export artifacts. Release owners review ingress limits, scanner evidence and migration/restore. Builder Lead owns synthetic checks only.

## JR-076 Import UI and audit prerequisites

`frontend/src/App.tsx` routes to the protected evidence placeholder. `AppShell.tsx` and `lib/auth.ts` already support synthetic session loading and sign-out. The branch has no Imports page, browser-connected import transport or published receipt. Existing Vitest coverage is jsdom with synthetic session responses.

The JR-073 adapter returns a typed receipt and original source UUIDs. V3 records file and source lineage, an initial batch timestamp and scoped UUID link rows, but no independently recorded actor or timestamp for each successful upload attempt. The private route deny-all and provisional tenant and browser controls still apply. The owner must approve actor visibility and retention, accepted issuer/roles, ingress and CSRF policy, and authorization for real evidence. The producer operator and release owners remain responsible for the real evidence and production gates listed above.

The synthetic continuation needs a scoped audit event written in the same transaction as the import, paired with a read-only receipt view. Keep direct access to original evidence, authenticated browser transport and failed-attempt retention outside the trial until policy is approved.
