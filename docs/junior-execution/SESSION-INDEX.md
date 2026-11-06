# JudgeIt: 24 numbered Work sessions (10 JRs each)

**This file partitions but does not replace the existing 12-phase, 240-JR roadmap.** The exact original requirements and acceptance criteria live in the referenced phase files.

Run one SESSION_NUMBER in one fresh Work chat. Source of truth at every restart: GitHub branch + `STEP-REGISTER.md` + `STEP-LOG.md` + `SESSION-HANDOFF.md` + `DECISIONS.md`, plus the original phase file. Do not assume the prior chat survives.

Odd sessions (A) open/resume a 20-JR phase branch; even sessions (B) continue the SAME branch and gate the 20-step phase PR. Never automatically start the next numbered 10-step session. Do not skip unmet prerequisite JRs.

| Session | Original phase | JR steps | Topic | Boundary |
|---:|---|---|---|---|
| 01 | 01A | JR-001–JR-010 | [Requirements and approved interface baseline](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/01-REQUIREMENTS-AND-APPROVED-INTERFACE-BASELINE.md) | Create/resume branch; checkpoint 10 JRs |
| 02 | 01B | JR-011–JR-020 | [Requirements and approved interface baseline](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/01-REQUIREMENTS-AND-APPROVED-INTERFACE-BASELINE.md) | Continue branch; original 20-JR phase gate and PR |
| 03 | 02A | JR-021–JR-030 | [Backend foundation and persistent schema](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/02-BACKEND-FOUNDATION-AND-PERSISTENT-SCHEMA.md) | Create/resume branch; checkpoint 10 JRs |
| 04 | 02B | JR-031–JR-040 | [Backend foundation and persistent schema](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/02-BACKEND-FOUNDATION-AND-PERSISTENT-SCHEMA.md) | Continue branch; original 20-JR phase gate and PR |
| 05 | 03A | JR-041–JR-050 | [Authentication, client foundation and isolation](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/03-AUTHENTICATION-CLIENT-FOUNDATION-AND-ISOLATION.md) | Create/resume branch; checkpoint 10 JRs |
| 06 | 03B | JR-051–JR-060 | [Authentication, client foundation and isolation](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/03-AUTHENTICATION-CLIENT-FOUNDATION-AND-ISOLATION.md) | Continue branch; original 20-JR phase gate and PR |
| 07 | 04A | JR-061–JR-070 | [Legacy PLogIt ingestion and provenance](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/04-LEGACY-PLOGIT-INGESTION-AND-PROVENANCE.md) | Create/resume branch; checkpoint 10 JRs |
| 08 | 04B | JR-071–JR-080 | [Legacy PLogIt ingestion and provenance](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/04-LEGACY-PLOGIT-INGESTION-AND-PROVENANCE.md) | Continue branch; original 20-JR phase gate and PR |
| 09 | 05A | JR-081–JR-090 | [Immutable evidence and review queue](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/05-IMMUTABLE-EVIDENCE-AND-REVIEW-QUEUE.md) | Create/resume branch; checkpoint 10 JRs |
| 10 | 05B | JR-091–JR-100 | [Immutable evidence and review queue](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/05-IMMUTABLE-EVIDENCE-AND-REVIEW-QUEUE.md) | Continue branch; original 20-JR phase gate and PR |
| 11 | 06A | JR-101–JR-110 | [Finding authoring and lifecycle](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/06-FINDING-AUTHORING-AND-LIFECYCLE.md) | Create/resume branch; checkpoint 10 JRs |
| 12 | 06B | JR-111–JR-120 | [Finding authoring and lifecycle](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/06-FINDING-AUTHORING-AND-LIFECYCLE.md) | Continue branch; original 20-JR phase gate and PR |
| 13 | 07A | JR-121–JR-130 | [CVSS scoring and prioritization](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/07-CVSS-SCORING-AND-PRIORITIZATION.md) | Create/resume branch; checkpoint 10 JRs |
| 14 | 07B | JR-131–JR-140 | [CVSS scoring and prioritization](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/07-CVSS-SCORING-AND-PRIORITIZATION.md) | Continue branch; original 20-JR phase gate and PR |
| 15 | 08A | JR-141–JR-150 | [SLA engine and finding governance](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/08-SLA-ENGINE-AND-FINDING-GOVERNANCE.md) | Create/resume branch; checkpoint 10 JRs |
| 16 | 08B | JR-151–JR-160 | [SLA engine and finding governance](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/08-SLA-ENGINE-AND-FINDING-GOVERNANCE.md) | Continue branch; original 20-JR phase gate and PR |
| 17 | 09A | JR-161–JR-170 | [Report assembly and review](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/09-REPORT-ASSEMBLY-AND-REVIEW.md) | Create/resume branch; checkpoint 10 JRs |
| 18 | 09B | JR-171–JR-180 | [Report assembly and review](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/09-REPORT-ASSEMBLY-AND-REVIEW.md) | Continue branch; original 20-JR phase gate and PR |
| 19 | 10A | JR-181–JR-190 | [JudgeIt → PatchIt remediation contract](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/10-JUDGEIT-PATCHIT-REMEDIATION-CONTRACT.md) | Create/resume branch; checkpoint 10 JRs |
| 20 | 10B | JR-191–JR-200 | [JudgeIt → PatchIt remediation contract](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/10-JUDGEIT-PATCHIT-REMEDIATION-CONTRACT.md) | Continue branch; original 20-JR phase gate and PR |
| 21 | 11A | JR-201–JR-210 | [Application security, reliability and accessibility](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/11-APPLICATION-SECURITY-RELIABILITY-AND-ACCESSIBILITY.md) | Create/resume branch; checkpoint 10 JRs |
| 22 | 11B | JR-211–JR-220 | [Application security, reliability and accessibility](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/11-APPLICATION-SECURITY-RELIABILITY-AND-ACCESSIBILITY.md) | Continue branch; original 20-JR phase gate and PR |
| 23 | 12A | JR-221–JR-230 | [End-to-end fixtures and release](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/12-END-TO-END-FIXTURES-AND-RELEASE.md) | Create/resume branch; checkpoint 10 JRs |
| 24 | 12B | JR-231–JR-240 | [End-to-end fixtures and release](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/12-END-TO-END-FIXTURES-AND-RELEASE.md) | Continue branch; original 20-JR phase gate and PR |

## Exact per-session task lists

### Session 01 | JR-001–JR-010
Original phase 1A: [Requirements and approved interface baseline](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/01-REQUIREMENTS-AND-APPROVED-INTERFACE-BASELINE.md)

- **JR-001**: Confirm User and role taxonomy prerequisites
- **JR-002**: Specify User and role taxonomy contract
- **JR-003**: Implement User and role taxonomy slice
- **JR-004**: Demonstrate User and role taxonomy valid flow
- **JR-005**: Reject User and role taxonomy hostile or failure flow
- **JR-006**: Confirm Standalone data ownership prerequisites
- **JR-007**: Specify Standalone data ownership contract
- **JR-008**: Implement Standalone data ownership slice
- **JR-009**: Demonstrate Standalone data ownership valid flow
- **JR-010**: Reject Standalone data ownership hostile or failure flow

### Session 02 | JR-011–JR-020
Original phase 1B: [Requirements and approved interface baseline](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/01-REQUIREMENTS-AND-APPROVED-INTERFACE-BASELINE.md)

- **JR-011**: Confirm Real PLogIt JSON baseline prerequisites
- **JR-012**: Specify Real PLogIt JSON baseline contract
- **JR-013**: Implement Real PLogIt JSON baseline slice
- **JR-014**: Demonstrate Real PLogIt JSON baseline valid flow
- **JR-015**: Reject Real PLogIt JSON baseline hostile or failure flow
- **JR-016**: Confirm Decisions and priority register prerequisites
- **JR-017**: Specify Decisions and priority register contract
- **JR-018**: Implement Decisions and priority register slice
- **JR-019**: Demonstrate Decisions and priority register valid flow
- **JR-020**: Reject Decisions and priority register hostile or failure flow

### Session 03 | JR-021–JR-030
Original phase 2A: [Backend foundation and persistent schema](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/02-BACKEND-FOUNDATION-AND-PERSISTENT-SCHEMA.md)

- **JR-021**: Confirm Java project bootstrap prerequisites
- **JR-022**: Specify Java project bootstrap contract
- **JR-023**: Implement Java project bootstrap slice
- **JR-024**: Demonstrate Java project bootstrap valid flow
- **JR-025**: Reject Java project bootstrap hostile or failure flow
- **JR-026**: Confirm PostgreSQL and Flyway prerequisites
- **JR-027**: Specify PostgreSQL and Flyway contract
- **JR-028**: Implement PostgreSQL and Flyway slice
- **JR-029**: Demonstrate PostgreSQL and Flyway valid flow
- **JR-030**: Reject PostgreSQL and Flyway hostile or failure flow

### Session 04 | JR-031–JR-040
Original phase 2B: [Backend foundation and persistent schema](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/02-BACKEND-FOUNDATION-AND-PERSISTENT-SCHEMA.md)

- **JR-031**: Confirm Evidence and finding data model prerequisites
- **JR-032**: Specify Evidence and finding data model contract
- **JR-033**: Implement Evidence and finding data model slice
- **JR-034**: Demonstrate Evidence and finding data model valid flow
- **JR-035**: Reject Evidence and finding data model hostile or failure flow
- **JR-036**: Confirm API and error conventions prerequisites
- **JR-037**: Specify API and error conventions contract
- **JR-038**: Implement API and error conventions slice
- **JR-039**: Demonstrate API and error conventions valid flow
- **JR-040**: Reject API and error conventions hostile or failure flow

### Session 05 | JR-041–JR-050
Original phase 3A: [Authentication, client foundation and isolation](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/03-AUTHENTICATION-CLIENT-FOUNDATION-AND-ISOLATION.md)

- **JR-041**: Confirm Auth and session service prerequisites
- **JR-042**: Specify Auth and session service contract
- **JR-043**: Implement Auth and session service slice
- **JR-044**: Demonstrate Auth and session service valid flow
- **JR-045**: Reject Auth and session service hostile or failure flow
- **JR-046**: Confirm Tenant authorization middleware prerequisites
- **JR-047**: Specify Tenant authorization middleware contract
- **JR-048**: Implement Tenant authorization middleware slice
- **JR-049**: Demonstrate Tenant authorization middleware valid flow
- **JR-050**: Reject Tenant authorization middleware hostile or failure flow

### Session 06 | JR-051–JR-060
Original phase 3B: [Authentication, client foundation and isolation](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/03-AUTHENTICATION-CLIENT-FOUNDATION-AND-ISOLATION.md)

- **JR-051**: Confirm CSRF, rate and upload controls prerequisites
- **JR-052**: Specify CSRF, rate and upload controls contract
- **JR-053**: Implement CSRF, rate and upload controls slice
- **JR-054**: Demonstrate CSRF, rate and upload controls valid flow
- **JR-055**: Reject CSRF, rate and upload controls hostile or failure flow
- **JR-056**: Confirm Accessible app shell prerequisites
- **JR-057**: Specify Accessible app shell contract
- **JR-058**: Implement Accessible app shell slice
- **JR-059**: Demonstrate Accessible app shell valid flow
- **JR-060**: Reject Accessible app shell hostile or failure flow

### Session 07 | JR-061–JR-070
Original phase 4A: [Legacy PLogIt ingestion and provenance](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/04-LEGACY-PLOGIT-INGESTION-AND-PROVENANCE.md)

- **JR-061**: Confirm Legacy envelope parser prerequisites
- **JR-062**: Specify Legacy envelope parser contract
- **JR-063**: Implement Legacy envelope parser slice
- **JR-064**: Demonstrate Legacy envelope parser valid flow
- **JR-065**: Reject Legacy envelope parser hostile or failure flow
- **JR-066**: Confirm Source identity and import journal prerequisites
- **JR-067**: Specify Source identity and import journal contract
- **JR-068**: Implement Source identity and import journal slice
- **JR-069**: Demonstrate Source identity and import journal valid flow
- **JR-070**: Reject Source identity and import journal hostile or failure flow

### Session 08 | JR-071–JR-080
Original phase 4B: [Legacy PLogIt ingestion and provenance](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/04-LEGACY-PLOGIT-INGESTION-AND-PROVENANCE.md)

- **JR-071**: Confirm Safe upload and evidence references prerequisites
- **JR-072**: Specify Safe upload and evidence references contract
- **JR-073**: Implement Safe upload and evidence references slice
- **JR-074**: Demonstrate Safe upload and evidence references valid flow
- **JR-075**: Reject Safe upload and evidence references hostile or failure flow
- **JR-076**: Confirm Import UI and audit prerequisites
- **JR-077**: Specify Import UI and audit contract
- **JR-078**: Implement Import UI and audit slice
- **JR-079**: Demonstrate Import UI and audit valid flow
- **JR-080**: Reject Import UI and audit hostile or failure flow

### Session 09 | JR-081–JR-090
Original phase 5A: [Immutable evidence and review queue](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/05-IMMUTABLE-EVIDENCE-AND-REVIEW-QUEUE.md)

- **JR-081**: Confirm Read-only source log model prerequisites
- **JR-082**: Specify Read-only source log model contract
- **JR-083**: Implement Read-only source log model slice
- **JR-084**: Demonstrate Read-only source log model valid flow
- **JR-085**: Reject Read-only source log model hostile or failure flow
- **JR-086**: Confirm Evidence sanitation and display prerequisites
- **JR-087**: Specify Evidence sanitation and display contract
- **JR-088**: Implement Evidence sanitation and display slice
- **JR-089**: Demonstrate Evidence sanitation and display valid flow
- **JR-090**: Reject Evidence sanitation and display hostile or failure flow

### Session 10 | JR-091–JR-100
Original phase 5B: [Immutable evidence and review queue](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/05-IMMUTABLE-EVIDENCE-AND-REVIEW-QUEUE.md)

- **JR-091**: Confirm Review queue and disposition prerequisites
- **JR-092**: Specify Review queue and disposition contract
- **JR-093**: Implement Review queue and disposition slice
- **JR-094**: Demonstrate Review queue and disposition valid flow
- **JR-095**: Reject Review queue and disposition hostile or failure flow
- **JR-096**: Confirm Evidence-to-finding association prerequisites
- **JR-097**: Specify Evidence-to-finding association contract
- **JR-098**: Implement Evidence-to-finding association slice
- **JR-099**: Demonstrate Evidence-to-finding association valid flow
- **JR-100**: Reject Evidence-to-finding association hostile or failure flow

### Session 11 | JR-101–JR-110
Original phase 6A: [Finding authoring and lifecycle](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/06-FINDING-AUTHORING-AND-LIFECYCLE.md)

- **JR-101**: Confirm Finding entity and stable IDs prerequisites
- **JR-102**: Specify Finding entity and stable IDs contract
- **JR-103**: Implement Finding entity and stable IDs slice
- **JR-104**: Demonstrate Finding entity and stable IDs valid flow
- **JR-105**: Reject Finding entity and stable IDs hostile or failure flow
- **JR-106**: Confirm Finding create/edit permissions prerequisites
- **JR-107**: Specify Finding create/edit permissions contract
- **JR-108**: Implement Finding create/edit permissions slice
- **JR-109**: Demonstrate Finding create/edit permissions valid flow
- **JR-110**: Reject Finding create/edit permissions hostile or failure flow

### Session 12 | JR-111–JR-120
Original phase 6B: [Finding authoring and lifecycle](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/06-FINDING-AUTHORING-AND-LIFECYCLE.md)

- **JR-111**: Confirm Finding review transition prerequisites
- **JR-112**: Specify Finding review transition contract
- **JR-113**: Implement Finding review transition slice
- **JR-114**: Demonstrate Finding review transition valid flow
- **JR-115**: Reject Finding review transition hostile or failure flow
- **JR-116**: Confirm Deduplication across assets/engagements prerequisites
- **JR-117**: Specify Deduplication across assets/engagements contract
- **JR-118**: Implement Deduplication across assets/engagements slice
- **JR-119**: Demonstrate Deduplication across assets/engagements valid flow
- **JR-120**: Reject Deduplication across assets/engagements hostile or failure flow

### Session 13 | JR-121–JR-130
Original phase 7A: [CVSS scoring and prioritization](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/07-CVSS-SCORING-AND-PRIORITIZATION.md)

- **JR-121**: Confirm CVSS v4.0 schema and validation prerequisites
- **JR-122**: Specify CVSS v4.0 schema and validation contract
- **JR-123**: Implement CVSS v4.0 schema and validation slice
- **JR-124**: Demonstrate CVSS v4.0 schema and validation valid flow
- **JR-125**: Reject CVSS v4.0 schema and validation hostile or failure flow
- **JR-126**: Confirm CVSS calculator integration prerequisites
- **JR-127**: Specify CVSS calculator integration contract
- **JR-128**: Implement CVSS calculator integration slice
- **JR-129**: Demonstrate CVSS calculator integration valid flow
- **JR-130**: Reject CVSS calculator integration hostile or failure flow

### Session 14 | JR-131–JR-140
Original phase 7B: [CVSS scoring and prioritization](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/07-CVSS-SCORING-AND-PRIORITIZATION.md)

- **JR-131**: Confirm CVE/CWE/OWASP references prerequisites
- **JR-132**: Specify CVE/CWE/OWASP references contract
- **JR-133**: Implement CVE/CWE/OWASP references slice
- **JR-134**: Demonstrate CVE/CWE/OWASP references valid flow
- **JR-135**: Reject CVE/CWE/OWASP references hostile or failure flow
- **JR-136**: Confirm Risk priority and override audit prerequisites
- **JR-137**: Specify Risk priority and override audit contract
- **JR-138**: Implement Risk priority and override audit slice
- **JR-139**: Demonstrate Risk priority and override audit valid flow
- **JR-140**: Reject Risk priority and override audit hostile or failure flow

### Session 15 | JR-141–JR-150
Original phase 8A: [SLA engine and finding governance](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/08-SLA-ENGINE-AND-FINDING-GOVERNANCE.md)

- **JR-141**: Confirm SLA policy version model prerequisites
- **JR-142**: Specify SLA policy version model contract
- **JR-143**: Implement SLA policy version model slice
- **JR-144**: Demonstrate SLA policy version model valid flow
- **JR-145**: Reject SLA policy version model hostile or failure flow
- **JR-146**: Confirm Deadline calculation service prerequisites
- **JR-147**: Specify Deadline calculation service contract
- **JR-148**: Implement Deadline calculation service slice
- **JR-149**: Demonstrate Deadline calculation service valid flow
- **JR-150**: Reject Deadline calculation service hostile or failure flow

### Session 16 | JR-151–JR-160
Original phase 8B: [SLA engine and finding governance](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/08-SLA-ENGINE-AND-FINDING-GOVERNANCE.md)

- **JR-151**: Confirm Manual exceptions and change audit prerequisites
- **JR-152**: Specify Manual exceptions and change audit contract
- **JR-153**: Implement Manual exceptions and change audit slice
- **JR-154**: Demonstrate Manual exceptions and change audit valid flow
- **JR-155**: Reject Manual exceptions and change audit hostile or failure flow
- **JR-156**: Confirm SLA UI and export fields prerequisites
- **JR-157**: Specify SLA UI and export fields contract
- **JR-158**: Implement SLA UI and export fields slice
- **JR-159**: Demonstrate SLA UI and export fields valid flow
- **JR-160**: Reject SLA UI and export fields hostile or failure flow

### Session 17 | JR-161–JR-170
Original phase 9A: [Report assembly and review](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/09-REPORT-ASSEMBLY-AND-REVIEW.md)

- **JR-161**: Confirm Report scope and structure prerequisites
- **JR-162**: Specify Report scope and structure contract
- **JR-163**: Implement Report scope and structure slice
- **JR-164**: Demonstrate Report scope and structure valid flow
- **JR-165**: Reject Report scope and structure hostile or failure flow
- **JR-166**: Confirm Safe rendered finding content prerequisites
- **JR-167**: Specify Safe rendered finding content contract
- **JR-168**: Implement Safe rendered finding content slice
- **JR-169**: Demonstrate Safe rendered finding content valid flow
- **JR-170**: Reject Safe rendered finding content hostile or failure flow

### Session 18 | JR-171–JR-180
Original phase 9B: [Report assembly and review](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/09-REPORT-ASSEMBLY-AND-REVIEW.md)

- **JR-171**: Confirm Report reviewer approval prerequisites
- **JR-172**: Specify Report reviewer approval contract
- **JR-173**: Implement Report reviewer approval slice
- **JR-174**: Demonstrate Report reviewer approval valid flow
- **JR-175**: Reject Report reviewer approval hostile or failure flow
- **JR-176**: Confirm Report export integrity prerequisites
- **JR-177**: Specify Report export integrity contract
- **JR-178**: Implement Report export integrity slice
- **JR-179**: Demonstrate Report export integrity valid flow
- **JR-180**: Reject Report export integrity hostile or failure flow

### Session 19 | JR-181–JR-190
Original phase 10A: [JudgeIt → PatchIt remediation contract](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/10-JUDGEIT-PATCHIT-REMEDIATION-CONTRACT.md)

- **JR-181**: Confirm Producer JSON schema prerequisites
- **JR-182**: Specify Producer JSON schema contract
- **JR-183**: Implement Producer JSON schema slice
- **JR-184**: Demonstrate Producer JSON schema valid flow
- **JR-185**: Reject Producer JSON schema hostile or failure flow
- **JR-186**: Confirm Asset/finding cardinality prerequisites
- **JR-187**: Specify Asset/finding cardinality contract
- **JR-188**: Implement Asset/finding cardinality slice
- **JR-189**: Demonstrate Asset/finding cardinality valid flow
- **JR-190**: Reject Asset/finding cardinality hostile or failure flow

### Session 20 | JR-191–JR-200
Original phase 10B: [JudgeIt → PatchIt remediation contract](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/10-JUDGEIT-PATCHIT-REMEDIATION-CONTRACT.md)

- **JR-191**: Confirm Score, priority and SLA serialization prerequisites
- **JR-192**: Specify Score, priority and SLA serialization contract
- **JR-193**: Implement Score, priority and SLA serialization slice
- **JR-194**: Demonstrate Score, priority and SLA serialization valid flow
- **JR-195**: Reject Score, priority and SLA serialization hostile or failure flow
- **JR-196**: Confirm Finalized-only export and audit prerequisites
- **JR-197**: Specify Finalized-only export and audit contract
- **JR-198**: Implement Finalized-only export and audit slice
- **JR-199**: Demonstrate Finalized-only export and audit valid flow
- **JR-200**: Reject Finalized-only export and audit hostile or failure flow

### Session 21 | JR-201–JR-210
Original phase 11A: [Application security, reliability and accessibility](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/11-APPLICATION-SECURITY-RELIABILITY-AND-ACCESSIBILITY.md)

- **JR-201**: Confirm Import attack surface prerequisites
- **JR-202**: Specify Import attack surface contract
- **JR-203**: Implement Import attack surface slice
- **JR-204**: Demonstrate Import attack surface valid flow
- **JR-205**: Reject Import attack surface hostile or failure flow
- **JR-206**: Confirm Authorization and CSRF matrix prerequisites
- **JR-207**: Specify Authorization and CSRF matrix contract
- **JR-208**: Implement Authorization and CSRF matrix slice
- **JR-209**: Demonstrate Authorization and CSRF matrix valid flow
- **JR-210**: Reject Authorization and CSRF matrix hostile or failure flow

### Session 22 | JR-211–JR-220
Original phase 11B: [Application security, reliability and accessibility](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/11-APPLICATION-SECURITY-RELIABILITY-AND-ACCESSIBILITY.md)

- **JR-211**: Confirm Backup, rollback and audit retention prerequisites
- **JR-212**: Specify Backup, rollback and audit retention contract
- **JR-213**: Implement Backup, rollback and audit retention slice
- **JR-214**: Demonstrate Backup, rollback and audit retention valid flow
- **JR-215**: Reject Backup, rollback and audit retention hostile or failure flow
- **JR-216**: Confirm Accessible responsive client prerequisites
- **JR-217**: Specify Accessible responsive client contract
- **JR-218**: Implement Accessible responsive client slice
- **JR-219**: Demonstrate Accessible responsive client valid flow
- **JR-220**: Reject Accessible responsive client hostile or failure flow

### Session 23 | JR-221–JR-230
Original phase 12A: [End-to-end fixtures and release](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/12-END-TO-END-FIXTURES-AND-RELEASE.md)

- **JR-221**: Confirm PLogIt → JudgeIt authentic fixture prerequisites
- **JR-222**: Specify PLogIt → JudgeIt authentic fixture contract
- **JR-223**: Implement PLogIt → JudgeIt authentic fixture slice
- **JR-224**: Demonstrate PLogIt → JudgeIt authentic fixture valid flow
- **JR-225**: Reject PLogIt → JudgeIt authentic fixture hostile or failure flow
- **JR-226**: Confirm JudgeIt → PatchIt contract fixture prerequisites
- **JR-227**: Specify JudgeIt → PatchIt contract fixture contract
- **JR-228**: Implement JudgeIt → PatchIt contract fixture slice
- **JR-229**: Demonstrate JudgeIt → PatchIt contract fixture valid flow
- **JR-230**: Reject JudgeIt → PatchIt contract fixture hostile or failure flow

### Session 24 | JR-231–JR-240
Original phase 12B: [End-to-end fixtures and release](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/12-END-TO-END-FIXTURES-AND-RELEASE.md)

- **JR-231**: Confirm Full CI and deployment gates prerequisites
- **JR-232**: Specify Full CI and deployment gates contract
- **JR-233**: Implement Full CI and deployment gates slice
- **JR-234**: Demonstrate Full CI and deployment gates valid flow
- **JR-235**: Reject Full CI and deployment gates hostile or failure flow
- **JR-236**: Confirm Release evidence and handoff prerequisites
- **JR-237**: Specify Release evidence and handoff contract
- **JR-238**: Implement Release evidence and handoff slice
- **JR-239**: Demonstrate Release evidence and handoff valid flow
- **JR-240**: Reject Release evidence and handoff hostile or failure flow

## Interruption and dependency rules

If a session is cut off or some JRs remain IN PROGRESS, repeat the **same** session number next time and resume the first unfinished eligible JR using repository evidence. An earlier BLOCKED JR may allow independent later JRs; record the dependency judgment. Neither a Git commit nor a synthetic-only fixture proves a task DONE.
