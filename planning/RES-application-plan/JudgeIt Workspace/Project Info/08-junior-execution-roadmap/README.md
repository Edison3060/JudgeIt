# JudgeIt — Junior Builder Execution Manual (JR-001–JR-240)

**This is a construction roadmap, not proof JudgeIt exists.** The repository contains plans and basic Docker Compose/Caddyfiles, not implemented backend/frontend. This manual has 240 precise work orders over 12 phases: four ownership tracks per phase, each with prerequisite, contract, implementation, success test and negative/failure test. Each JR includes Where, Do exactly, Pass/evidence and Mistake to avoid.

**Read in order:** [suite research](../../../Suite%20-%20Research%20Refresh%202026-11-02.md), [master spec](../../../Suite%20-%20Master%20Spec.md), [handoff analysis](../../../Suite%20-%20Handoff%20Contracts%20and%20Evidence.md), [open scoping decisions](../../../Suite%20-%20To%20Be%20Scoped.md), [JudgeIt Product Spec](../JudgeIt%20-%20Product%20Spec.md), [historical first-pass Build Plan](../JudgeIt%20-%20Build%20Plan.md), this manual and task-specific contracts. Signed decisions override initial proposals; verified producer bytes override historical expectations.

**Non-negotiable:** PLogIt → JudgeIt is one-way offline JSON; JudgeIt has its **own DB** and **distinct finding IDs**. Current PLogIt exports selected APPROVED/EXPORTED logs and **attachment filenames only** in unversioned JSON. JudgeIt must read this legacy format and preserve original source UUIDs before negotiating any future versioned pack. No CVSS score or SLA policy is approved merely by this plan.

## Phases and gates

| Phase | JR range | Detailed guide | Exit requirement |
|---|---|---|---|
| 01 | JR-001–JR-020 | [Requirements and approved interface baseline](01-REQUIREMENTS-AND-APPROVED-INTERFACE-BASELINE.md) | Resolve user-owned product boundaries, tenancy and legacy producer contract before implementing features |
| 02 | JR-021–JR-040 | [Backend foundation and persistent schema](02-BACKEND-FOUNDATION-AND-PERSISTENT-SCHEMA.md) | Create a health-checked, migration-controlled backend with isolated domain ownership |
| 03 | JR-041–JR-060 | [Authentication, client foundation and isolation](03-AUTHENTICATION-CLIENT-FOUNDATION-AND-ISOLATION.md) | Provide browser shell, session security and reproducible tenant-scoped HTTP tests |
| 04 | JR-061–JR-080 | [Legacy PLogIt ingestion and provenance](04-LEGACY-PLOGIT-INGESTION-AND-PROVENANCE.md) | Import exactly the current producer file with strict validation and visible completeness caveats |
| 05 | JR-081–JR-100 | [Immutable evidence and review queue](05-IMMUTABLE-EVIDENCE-AND-REVIEW-QUEUE.md) | Keep source evidence unchanged while auditors form judgments in separate records |
| 06 | JR-101–JR-120 | [Finding authoring and lifecycle](06-FINDING-AUTHORING-AND-LIFECYCLE.md) | Turn evidence into defensible finding records without conflating source and interpretation |
| 07 | JR-121–JR-140 | [CVSS scoring and prioritization](07-CVSS-SCORING-AND-PRIORITIZATION.md) | Preserve standard-specific fields and separate technical severity, risk priority and SLA |
| 08 | JR-141–JR-160 | [SLA engine and finding governance](08-SLA-ENGINE-AND-FINDING-GOVERNANCE.md) | Assign explainable deadlines with policy version, timezone and exemption audit |
| 09 | JR-161–JR-180 | [Report assembly and review](09-REPORT-ASSEMBLY-AND-REVIEW.md) | Publish a client-facing auditor report distinct from PLogIt's raw evidence PDF |
| 10 | JR-181–JR-200 | [JudgeIt → PatchIt remediation contract](10-JUDGEIT-PATCHIT-REMEDIATION-CONTRACT.md) | Publish producer-owned versioned tasks with enough stable asset references and SLA history |
| 11 | JR-201–JR-220 | [Application security, reliability and accessibility](11-APPLICATION-SECURITY-RELIABILITY-AND-ACCESSIBILITY.md) | Prove JudgeIt can withstand hostile files, concurrency and service failures without evidence corruption |
| 12 | JR-221–JR-240 | [End-to-end fixtures and release](12-END-TO-END-FIXTURES-AND-RELEASE.md) | End only after actual producer fixture, consumer contract, security and deployment checks pass |

## Junior runbook

1. Read the JR plus signed source spec/decision. If a needed contract remains open, mark BLOCKED, do not invent values.
2. Implement the smallest owning Java/React/SQL unit (Spring Boot / Java 21, PostgreSQL, React/Vite are **candidate baselines**, not yet locked for JudgeIt). No code comments in application source per standing workspace rule; config may have comments.
3. Run a positive case, malicious/negative case, database/HTTP integration tests and browser behavior when UI is involved. Use synthetic, tenant-separated data.
4. Record actual Git SHA, migration and schema versions, exact test command and exit status, reviewed change and rollback in [PROGRESS-TRACKER.md](PROGRESS-TRACKER.md).
5. Do not pass a phase until all required tests and owner decisions are complete. Later phases must not break earlier ones.

Supporting files: [implementation ownership map](IMPLEMENTATION-FILE-MAP.md), [reference recipes](REFERENCE-RECIPES.md), [senior guardrails](SENIOR-GUARDRAILS-AND-DEBUG-DECISIONS.md), [status tracker](PROGRESS-TRACKER.md).

**Status:** all 240 tasks NOT STARTED. Writing this manual does not add app functionality, prove CI, or deploy JudgeIt.
