# JudgeIt - Build Plan (Slice Roadmap, first pass)

> **2026-11-02 STATUS:** Slice 0 scaffolding only; Slices 1–11 pending. Before Slice 1, formalize actual PLogIt JSON export fixture/versioning/attachments and JudgeIt's tenant/role model. Read [research](../../Suite%20-%20Research%20Refresh%202026-11-02.md) and [roadmap](../../Suite%20-%20Modernization%20Roadmap.md). No implementation starts by reading this roadmap.

> **Purpose:** The slice-by-slice roadmap for building JudgeIt. The slices are first-pass and are refined as the open items in `Suite - To Be Scoped.md` are scoped and signed off.
> **Status legend:** done / in progress / pending / deferred. All slices are pending, because no application code exists yet.
> **Related:** [`JudgeIt - Product Spec.md`](./JudgeIt%20-%20Product%20Spec.md) (the bible), [`JudgeIt - Process Log.md`](./JudgeIt%20-%20Process%20Log.md) (per-slice decisions).

---

## At-a-glance

| # | Slice | Status | Depends on |
|---|-------|--------|------------|
| 0 | Repo scaffolding | done | - |
| 1 | Spring Boot skeleton + Flyway baseline | pending | 0 |
| 2 | React + Vite skeleton + theme tokens | pending | 0 |
| 3 | Auth (Spring Security) | pending | 1, 2 |
| 4 | Evidence pack ingestion | pending | 3 |
| 5 | Finding promotion (raw log to finding) | pending | 4 |
| 6 | Scoring and references (CVSS, CVE) | pending | 5 |
| 7 | SLA engine and deadlines | pending | 6 |
| 8 | Cross-engagement finding persistence | pending | 5 |
| 9 | Report generator (client deliverable) | pending | 6, 7 |
| 10 | Remediation tasks export (`remediation-tasks.json`) | pending | 7 |
| 11 | Deploy + server hardening | pending | 10 |

**Likely deferred (honesty, not commitment):** live ingestion scheduling, live network sync with PLogIt or PatchIt, backward status updates from PatchIt, real-time multi-auditor collaboration.

The slice numbers mirror PLogIt's structure deliberately, so the two codebases read in parallel. The actual scope of each slice is decided when that slice is started, because the open items in `Suite - To Be Scoped.md` shape the data model and the API contracts.

---

## Slice 0: Repo scaffolding (done)

**Scope:** The repo skeleton, with no application code.

**Files:**
- `.gitignore`, `.gitattributes`, `.editorconfig`
- `.env.example` (documented placeholders, no real secrets)
- `docker-compose.yml` (dev, profile trick so a bare `docker compose up` only starts Postgres)
- `docker-compose.prod.yml` (prod, loopback ports, optional Caddy)
- `Caddyfile` (reverse proxy and auto-TLS template)
- `.github/workflows/ci.yml` (Semgrep and Trivy blocking, file-existence guards, SHA-pinned actions)
- `README.md` (product-facing)
- Empty `backend/` and `frontend/` dirs (`.gitkeep`)

**Done:** The scaffolding is in place. CI is green from day one (the backend and frontend jobs skip cleanly until their code exists, and the scanners run immediately).

---

## Slice 1: Spring Boot skeleton + Flyway baseline (pending)

**Scope:** Spring Boot boots, connects to Postgres, Flyway runs migrations, and `/api/health` works.

**What gets built:**
- `pom.xml` (Spring Boot 3.5.16, JPA, Security, Flyway, Validation, Lombok)
- `application.yml` and dev and prod profiles
- The main application class at `io.muzoo.ssc.judgeit`
- A `HealthController` (`/api/health`)
- A temporary `SecurityConfig` (only `/api/health` public)
- An empty Flyway migration directory (the schema arrives when the finding data model is scoped)
- A multi-stage `Dockerfile` (non-root runtime user)
- A context-load test

**Pattern to name:** Repository (DIP), once entities exist.

**Depends on scoping:** none for this slice. The skeleton proves the pipeline works before any data model is decided.

---

## Slice 2: React + Vite skeleton + theme tokens (pending)

**Scope:** The frontend boots, the theme system is in place, and it is wired to nothing yet.

**What gets built:**
- `package.json` (React 18, Vite 6, TypeScript, Tailwind 3.4, ESLint 9 flat config, TanStack Query, react-router-dom)
- The Vite, TypeScript, Tailwind, PostCSS, and ESLint config files
- `index.html`
- A theme system via CSS variables (light and dark, matching the suite's visual consistency with PLogIt)
- An `AppShell` layout with a theme toggle
- A Login placeholder page
- An API client wrapper (apiFetch with `credentials: include`)
- A Vite proxy that puts `/api` on the same origin as the SPA in development
- A multi-stage `Dockerfile` (build on Node, serve on Nginx as a non-root user)
- An `nginx.conf` for the in-container SPA static server

**Depends on scoping:** none for this slice.

---

## Slice 3: Auth (Spring Security) (pending)

**Scope:** Real auth end-to-end. Register, login, logout, `/api/auth/me`. Session cookies (httpOnly, Secure, SameSite), BCrypt, CSRF token wired for the SPA.

**Depends on scoping:** the user and role model for JudgeIt. PLogIt has per-engagement roles (leader, member). JudgeIt may have global roles (auditor, lead auditor) or per-engagement roles, or both. This is an open item.

---

## Slice 4: Evidence pack ingestion (pending)

**Scope:** An ingestion endpoint that accepts an `evidence-pack.json` from PLogIt and lands the raw logs in a review queue.

**Depends on scoping:** the formal `evidence-pack.json` schema (extracted from PLogIt's actual export output, see `Suite - To Be Scoped.md` section 2.1), and the review queue data model.

---

## Slice 5: Finding promotion (pending)

**Scope:** Convert a raw imported log into a formal finding. The finding carries severity, references, affected assets, and the source PLogIt log UUID (the golden thread).

**Depends on scoping:** the finding data model (section 3 of `Suite - To Be Scoped.md`), and the UUID golden thread convention (section 5).

---

## Slice 6: Scoring and references (pending)

**Scope:** CVSS calculator, CVE references, deduplication of the same vulnerability across hosts.

**Depends on scoping:** the CVSS representation, the CVE reference model, and the deduplication rules.

---

## Slice 7: SLA engine and deadlines (pending)

**Scope:** Remediation deadlines attached per finding, with configurable rules (critical equals 7 days, low equals 90 days, and so on).

**Depends on scoping:** the SLA rules and how they are configured.

---

## Slice 8: Cross-engagement finding persistence (pending)

**Scope:** Findings persist across engagements, so the auditor can see which clients keep making the same mistake. This is the persistence advantage JudgeIt has over PLogIt.

**Depends on scoping:** the cross-engagement finding relationship, and whether a finding is tied to one engagement or floats free.

---

## Slice 9: Report generator (pending)

**Scope:** The polished, branded client deliverable. Methodology, executive summary, findings table.

**Depends on scoping:** the report format and sections, and the export formats (PDF for humans, possibly JSON or CSV for tool ingestion).

---

## Slice 10: Remediation tasks export (pending)

**Scope:** The `remediation-tasks.json` export. This is the contract JudgeIt owns and PatchIt consumes.

**Depends on scoping:** the `remediation-tasks.json` schema (section 2.2 of `Suite - To Be Scoped.md`).

---

## Slice 11: Deploy + server hardening (pending)

**Scope:** Deploy JudgeIt to a server with SSL and a domain. The deploy is environment-specific and is done by whoever hosts the project. This slice covers the documentation and the production Compose verification, not the actual server provisioning.

**Depends on:** Slice 10.

---

*End of first-pass Build Plan. The slices are a starting point, not a commitment. Each slice is scoped in detail when it is started.*


## 2026 readiness gates and first work package
1. Collect an actual PLogIt JSON fixture and document its approved/exported inclusion, unversioned fields and attachment filename limitations.
2. Scope JudgeIt tenant model, finding/evidence many-to-many links, immutable imported snapshot, CVSS v4 version/vector and export ownership.
3. Adopt a tested, supported Spring Boot/Java/Node/React baseline rather than copying the July pinned numbers; source PLogIt currently runs Boot 4.1.1.
4. Run complete CI and a real PLogIt-to-JudgeIt round-trip before marking the importer delivered. No app code exists currently.
