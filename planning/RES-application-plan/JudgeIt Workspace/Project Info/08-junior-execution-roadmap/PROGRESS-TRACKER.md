# JudgeIt — execution tracker

All 240 steps are **NOT STARTED**. Decision approvals, source implementation, tests, CI merge, deployment and production verification are separate facts. Status: NOT STARTED, IN PROGRESS, IN REVIEW, BLOCKED, DONE.

| Phase | JR range | Status | Git SHA / Schema | HTTP+negative proof | Browser/CI proof | Reviewer |
|---|---|---|---|---|---|---|
| 01 Requirements and approved interface baseline | JR-001–JR-020 | NOT STARTED | — | — | — | — |
| 02 Backend foundation and persistent schema | JR-021–JR-040 | NOT STARTED | — | — | — | — |
| 03 Authentication, client foundation and isolation | JR-041–JR-060 | NOT STARTED | — | — | — | — |
| 04 Legacy PLogIt ingestion and provenance | JR-061–JR-080 | NOT STARTED | — | — | — | — |
| 05 Immutable evidence and review queue | JR-081–JR-100 | NOT STARTED | — | — | — | — |
| 06 Finding authoring and lifecycle | JR-101–JR-120 | NOT STARTED | — | — | — | — |
| 07 CVSS scoring and prioritization | JR-121–JR-140 | NOT STARTED | — | — | — | — |
| 08 SLA engine and finding governance | JR-141–JR-160 | NOT STARTED | — | — | — | — |
| 09 Report assembly and review | JR-161–JR-180 | NOT STARTED | — | — | — | — |
| 10 JudgeIt → PatchIt remediation contract | JR-181–JR-200 | NOT STARTED | — | — | — | — |
| 11 Application security, reliability and accessibility | JR-201–JR-220 | NOT STARTED | — | — | — | — |
| 12 End-to-end fixtures and release | JR-221–JR-240 | NOT STARTED | — | — | — | — |

```text
Task: JR-___ / phase:
Owner / date / status:
Open question and approved decision reference:
Existing vs proposed source paths:
Files changed, migration/schema version, Git SHA:
Command/HTTP input fixture (synthetic, redacted):
Expected behavior and observed output:
Malicious, duplicate, authorization or crash test result:
Frontend accessibility / browser checks:
CI result (Maven, npm, Semgrep, Trivy):
Known gaps, rollback, reviewer approval:
Next exact JR and dependency:
```

Never record credentials, private pentest content or real user identifiers in Git. An actual import or release cannot be marked DONE from a proposed JSON Schema or stub API.
