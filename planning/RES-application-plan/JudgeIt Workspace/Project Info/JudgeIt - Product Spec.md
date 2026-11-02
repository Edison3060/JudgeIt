# JudgeIt: Product Specification (v1, first pass)

> **2026-11-02 REBASELINE — first-pass spec, no JudgeIt application code.** Suite-level foundations remain; the dated [suite research](../../Suite%20-%20Research%20Refresh%202026-11-02.md), [handoff contract](../../Suite%20-%20Handoff%20Contracts%20and%20Evidence.md) and [roadmap](../../Suite%20-%20Modernization%20Roadmap.md) supersede stale stack/status assumptions. Source PLogIt is Spring Boot 4.1.1, not 3.5.16; new-app stack not yet locked. Current exporter omits DRAFT/SUBMITTED/REJECTED logs and exports attachment filenames without bytes. JudgeIt must consume the **real legacy producer format first** and negotiate enhancements instead of assuming a complete versioned evidence pack.

> **Status:** First-pass scoping. Not locked. This document carries the product direction derived from `Suite - Master Spec.md` (sections 7 and 12). It is the starting point for review. Everything in it is open to change until the user signs off, slice by slice, during the build.
> **What this is:** The product spec for JudgeIt, the judgment layer of the suite. It holds who JudgeIt is for, what it does, what it refuses to do, and the high-level feature shape.
> **Last updated:** 2026-07-26.

---

## 1. Product summary

JudgeIt is the judgment layer of a four-app cybersecurity suite. It sits second in a one-way pipeline:

```
PLogIt (capture)  ->  JudgeIt (judge)  ->  PatchIt (fix)  ->  GaugeIt (understand)
```

A pentester captures raw activity in PLogIt and exports an `evidence-pack.json`. JudgeIt ingests that file, and an auditor turns the raw activity into formal findings, scores each finding by severity, attaches references (CVE, CVSS), writes the client report, and assigns remediation deadlines. JudgeIt then exports a `remediation-tasks.json` that PatchIt, the blue team tool, picks up.

The job of JudgeIt is judgment, not capture and not fixing. The raw logs come in from PLogIt. The curated, scored, actionable findings go out to PatchIt. JudgeIt owns exactly the judgment that PLogIt refused to make.

### Design principles (inherited from the suite)

1. **Judge, do not fix.** Scoring, referencing, and deadline assignment happen here. Fixing is PatchIt's job.
2. **Findings outlive engagements.** A finding is a persistent, cross-engagement object, unlike a PLogIt log which is tied to one engagement. This is what makes JudgeIt a real product instead of a reskin of PLogIt.
3. **Nothing is discarded on import.** Every raw log from the evidence pack lands in a review queue. JudgeIt adds its layer of judgment on top. Nothing the pentester captured is lost.
4. **The handoff is a file, not a network call.** JudgeIt and PatchIt do not share a database and do not call each other over the network. A single JSON file is the only connection.

---

## 2. Locked decisions (from the suite master spec)

These come straight from `Suite - Master Spec.md` and are not reopened here.

| # | Decision | Choice |
|---|---|---|
| S1 | Primary entity | The **finding**. A finding is a different object from a PLogIt log. It has severity, references, affected assets, and a lifecycle that outlives any single engagement. |
| S2 | Primary verb | **Judge.** Promote raw activity to findings, score, reference, set SLAs. |
| S3 | Place in the pipeline | Second. Ingests from PLogIt, produces for PatchIt. Never speaks to PatchIt's format, only PLogIt's. |
| S4 | What it produces | `remediation-tasks.json`, a file of formal findings with severity, SLAs, and target assets. |
| S5 | What it refuses | Fixing. Owning assets or tracking them over time. Aggregating risk at the leadership level. |
| S6 | Architecture | Shared-nothing. Own database. Connects to PLogIt and PatchIt only through the JSON handoff files. |

---

## 3. Tech stack (baseline, not locked)

The baseline is that JudgeIt matches PLogIt for consistency across the suite. This makes it easy for one developer to move across the four codebases. Any divergence is a deliberate later decision, recorded in `Suite - To Be Scoped.md` section 6.

| Layer | Choice |
|---|---|
| Backend | Spring Boot 3.5.16, Java 21, Maven |
| Persistence | Spring Data JPA, Hibernate with `ddl-auto: validate`, PostgreSQL 16, Flyway |
| Security | Spring Security, session cookies (httpOnly, Secure, SameSite), CSRF token, BCrypt |
| Frontend | React 18, Vite 6, TypeScript, Tailwind CSS 3.4 |
| CI/CD | GitHub Actions with Semgrep and Trivy, both blocking |
| Deploy | Self-hosted VPS with SSL and a domain (reverse proxy is the deployer's choice) |

**Package root:** `io.muzoo.ssc.judgeit`. This keeps the `io.muzoo.ssc` prefix that PLogIt uses.

---

## 4. Core features (high-level, from the master spec)

These are the feature areas the suite master spec section 7 calls out. The detailed behavior of each is part of the scoping work that happens slice by slice.

### 4.1 Pipeline ingestion

Import the `evidence-pack.json` from PLogIt directly. The raw logs land in a review queue, nothing discarded, with the auditor's own layer of judgment added on top. The ingestion endpoint consumes the file PLogIt already exports today.

### 4.2 Finding promotion

Convert raw activity logs into formal findings. A finding is a different entity from a log. It carries severity, references, affected assets, and a lifecycle that outlives any single engagement. The promotion step is where the auditor's judgment turns raw capture into a defensible business risk.

### 4.3 Scoring and SLA engine

CVSS calculators, CVE references, deduplication of the same vulnerability across hosts, and remediation deadlines attached per finding. For example, critical equals 7 days, low equals 90 days. The exact SLA rules are open and need scoping (see `Suite - To Be Scoped.md` section 2.2).

### 4.4 Report generator

Build the polished, branded client deliverable with methodology, executive summary, and a findings table. This is the report PLogIt explicitly excludes as someone else's job. The exact report format and sections are open and need scoping.

### 4.5 Cross-engagement trends

See which clients keep making the same mistake, because findings outlive any single engagement. This is the persistence advantage JudgeIt has over PLogIt.

---

## 5. The handoff contracts

JudgeIt owns two handoff contracts. Both are detailed in `Suite - To Be Scoped.md`.

### 5.1 Ingests from PLogIt: `evidence-pack.json`

- **Producer:** PLogIt (built and deployed).
- **Status:** partly exists. PLogIt already exports JSON, so the producer side is real. The formal schema needs to be extracted from PLogIt's actual export output and written down as the contract JudgeIt consumes.

### 5.2 Produces for PatchIt: `remediation-tasks.json`

- **Producer:** JudgeIt.
- **Consumer:** PatchIt.
- **Status:** not designed. The field-by-field schema is open. It contains formal findings with severity, CVSS or other scores, CVE references, affected target assets, remediation SLAs, and deadlines. It does not contain the pentester's raw scratchpad notes.

---

## 6. Why JudgeIt is a real product, not a reskin

PLogIt is engagement-centric and ephemeral. One pentest at a time, logs tied to one engagement, the whole thing captured honestly and exported. JudgeIt is finding-centric and persistent. A finding is tracked across clients, compared over time, and lives on after the engagement that produced it closes.

The whole data model inverts. The primary entity changes from the log (ephemeral, engagement-bound) to the finding (persistent, cross-engagement). The user changes from the pentester (capturing in the trenches) to the auditor (judging from above). The output changes from an evidence pack (raw and honest) to a remediation task list (curated and scored).

That is why JudgeIt is a separate app and not a feature inside PLogIt. If JudgeIt's judgment lived inside PLogIt, the clean capture-everything-judge-nothing principle would collapse.

---

## 7. What JudgeIt deliberately does not do

- **It does not fix anything.** PatchIt owns the fix.
- **It does not own assets or track them over time.** PatchIt owns continuous asset ownership.
- **It does not aggregate risk at the leadership level.** GaugeIt owns the leadership view.
- **It does not capture raw pentest activity.** PLogIt owns capture.

These boundaries are the product. If JudgeIt started doing PatchIt's job or GaugeIt's job, the clean separation would collapse and the suite would turn back into a monolith.

---

## 8. Open scoping items

Everything that is not yet decided lives in `Suite - To Be Scoped.md`. For JudgeIt specifically, the open items are:

- The finding data model (fields, severity representation, CVSS, the finding-to-log relationship, deduplication across hosts, the SLA model, cross-engagement persistence).
- The API contract (ingestion endpoint, finding CRUD, the review and promotion path, the SLA assignment endpoint, the report export endpoint, the `remediation-tasks.json` export endpoint).
- The `remediation-tasks.json` export schema (the contract JudgeIt owns and PatchIt consumes).
- The UUID golden thread convention (how the source PLogIt log UUID is carried on each finding).
- The report format and sections.
- The SLA rules and how they are configured.

Each of these is scoped and signed off during the build, slice by slice, and the decision moves into this spec as a locked item.

---

## 9. Deferred or out of scope (v1)

- Automated ingestion scheduling. Ingestion is a manual file import for v1.
- Live network sync with PLogIt or PatchIt. The file handoff is the baseline.
- Backward status updates from PatchIt. The flow is strictly one-way.
- Real-time collaboration on the same finding by multiple auditors.

---

*End of first-pass Product Spec. This is the starting point for review, not a locked document. Each section is refined and locked during the build.*


## 2026-11-02 research-derived requirements (proposed; not locked)
- Import real unversioned PLogIt JSON as currently serialized, with approved/exported-log inclusion semantics. The consumer must report excluded records rather than promise “nothing discarded”; plan an optional future versioned pack subject to PLogIt approval.
- Add immutable source evidence, source log UUID references, import idempotency, a deliberately chosen finding-to-log cardinality, manual auditor review and a per-tenant authorization model.
- Score and display CVSS **v4.0** including vector, version and Base/Threat/Environmental nomenclature, while retaining compatibility for legacy v3.1 values when imported. Keep severity separate from risk-based priority and SLA policy.
- Validate and limit untrusted imported Markdown, filenames and attachments. Define audit, retention, redaction and report export security, and explicit non-goals for compliance attestation.
- Gate each slice with Spring Boot/React stack version decision, migration tests, PostgreSQL/Testcontainers, real HTTP authorization+CSRF checks, CI scanners, generated schema fixtures and browser smoke test.
- Primary references: https://www.first.org/cvss/v4.0/specification-document ; https://asvs.owasp.org/ ; https://json-schema.org/draft/2020-12/ .
