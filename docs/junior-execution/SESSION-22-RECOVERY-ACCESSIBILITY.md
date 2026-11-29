# Session 22 recovery and accessibility evidence

Phase 11 stacks on unmerged Phase 10 at `763125d27cb3b6f17f2bede8ae5ae258dfa27727`. Baseline Phase 11 head is `9ad6a510aacc0f422bbe62233103cc16bc5b79b7`. Builder Lead self-review.

## JR-211

The phase tree and source confirm Postgres 16 in Compose and CI. The application migration is V1 only. Test-only V2/V3 create immutable source records and import journals. Finding records can be seeded against V2 and report approvals remain process-local, with no report snapshot migration. Existing Flyway tests cover transactional failure. The branch tree contains no operations runbook or backup harness. Operations owns recovery access and RPO/RTO. Privacy owns data classification, retention and redaction. The release reviewer owns rollback and serving approval. Planned evidence is synthetic CI recovery only.

## JR-212

Defined archive integrity, tenant/evidence/finding and journal checks, rollback procedures, readmission controls, redaction boundaries and decision owners. Retention duration, RPO/RTO, legal holds, authoritative staging permissions and real report recovery need approval. The PostgreSQL 16 documentation confirms single-transaction restores stop on error.

## JR-213

Added a shell library for an isolated PostgreSQL 16 container, temporary owner-only artifacts, checksum validation, transactional restore and exact snapshot comparison. `sh -n scripts/session-22-recovery-lib.sh` passed. The integration drill and runtime results follow in JR-214 and JR-215.

## JR-214

The drill builds test migrations V2/V3 and seeds one scoped tenant, original source UUID, import batch, linked finding and fixture-only report revision. The verifier requires one complete source snapshot, verifies digest and association invariants and compares exact rows after restore. Shell syntax passed. The local drill could not create a default temporary directory. PostgreSQL runtime evidence is pending GitHub Actions.

## JR-215

Added assertions for a transactional restore conflict with one untouched existing table, valid archive with missing journal association, archive digest mismatch, and rejection of a restored immutable journal update. Shell syntax passed. On retry with a scoped temporary directory, the runtime drill reported `docker: not found` locally. GitHub Actions runtime evidence is pending.

## JR-216

Reviewed App routes, AppShell, Login, Imports, ReviewQueue, EvidenceDetail, SLA and existing Chrome smoke. Live client only exposes protected empty states, and isolated import/review components have no release-approved transport. The report HTML renderer has semantic markup and the PDF exporter lacks verified assistive-technology support. CSS permits long values and native file controls to force overflow at narrow widths. AppShell uses route focus, with skip-link behavior untested in the existing browser script. Frontend owns reflow/focus fixes. Accessibility and product reviewers own assistive-technology acceptance and complete authenticated workflow.
