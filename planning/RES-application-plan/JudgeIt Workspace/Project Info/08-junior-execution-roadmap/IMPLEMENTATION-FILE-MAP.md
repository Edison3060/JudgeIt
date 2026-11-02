# JudgeIt source ownership and integration contracts

**Proposed future paths** below are relative to `JudgeIt Workspace/JudgeIt`; most do **not exist yet**. Current committed app directory contains Caddyfile, README and dev/prod Compose only. The architecture and package naming are proposals until confirmed at JR-001–020.

| Proposed path | Domain owner, responsibility | Earliest phase |
|---|---|---|
| `backend/pom.xml`, `backend/src/main/java/io/muzoo/ssc/judgeit/JudgeItApplication.java` | Boot, Java build and health | 02 |
| `backend/src/main/resources/db/migration` | Flyway schema owner | 02 |
| `.../security/TenantGuard.java`, `.../security/SecurityConfig.java` | Session, CSRF, tenant authorization | 03 |
| `.../web/AuthController.java` | Registration/sign-in/logout HTTP | 03 |
| `.../ingest/LegacyPLogItParser.java` | Exact legacy producer decoding, never edits source evidence | 04 |
| `.../service/ImportService.java`, `.../repository/ImportRepository.java` | Atomic batch import, duplicate/conflict journal | 04 |
| `.../domain/SourceEvidence.java`, `.../web/EvidenceController.java` | Immutable source log/engagement data | 04–05 |
| `.../service/ReviewQueueService.java` | Auditor disposition without overwriting source | 05 |
| `.../domain/Finding.java`, `.../service/FindingService.java` | Finding UUID, lifecycle, tenant-safe evidence references | 06 |
| `.../service/FindingReviewService.java` | Legal review transitions and audit | 06 |
| `.../scoring/CvssCalculator.java`, `.../scoring/CvssValidator.java` | Standard-specific CVSS vectors and score | 07 |
| `.../service/PriorityService.java` | Risk priority separate from score/severity | 07 |
| `.../service/SlaService.java` | Versioned SLA policy, due time and override audit | 08 |
| `.../report/ReportRenderService.java`, `.../web/ReportController.java` | Finalized client report and access | 09 |
| `.../service/RemediationExportService.java` | Producer-owned versioned remediation-tasks.json | 10 |
| `frontend/src/pages/Imports.tsx`, `ReviewQueue.tsx`, `EvidenceDetail.tsx` | Import and immutable evidence UI | 03–05 |
| `frontend/src/pages/FindingDetail.tsx`, `Reports.tsx` | Finding/scoring/report UX | 06–09 |
| `JudgeIt/contracts/remediation-tasks.schema.json` (proposed) | Exact handoff producer schema and fixtures | 10 |

For `...`, expand `backend/src/main/java/io/muzoo/ssc/judgeit`. PLogIt owns its export contract, and JudgeIt owns its import reader. JudgeIt owns the remediation task format and PatchIt must not redefine it independently. Use schema versioning and test fixtures rather than implicit cross-app network calls.
