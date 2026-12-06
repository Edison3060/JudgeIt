# Rescore

A web application for security assessors and auditors to ingest raw penetration-test evidence, triage and promote logs into formal findings, score severity with **CVSS v4.0**, attach CVE/CWE/OWASP references, generate approved PDF assessment reports, and export structured remediation tasks downstream.

Rescore is stage 2 of the **RES Suite**, a four-application security operations suite:

```mermaid
flowchart LR
    A["1. Research (Pentest Logging)\ncapture activity\n+ evidence pack"] -->|"JSON export"| B["2. Rescore (Audit & Triage)\nCVSS v4.0, findings,\nPDF reports"]
    B -->|"rescore-remediation/1"| C["3. Resolve (Remediation)\nassets, tickets, SLAs,\nretest verification"]
    C -->|"resolve-posture-export/0"| D["4. Result (Executive Posture)\nKPIs, compliance controls,\nboard briefs"]
```

- **Live suite**: [Research](https://research.weilong.dev) | [Rescore](https://rescore.weilong.dev) | [Resolve](https://resolve.weilong.dev) | [Result](https://result.weilong.dev)

While **Research** captures raw operator activity without judgment, **Rescore** is where technical judgment happens: evidence is reviewed, deduplicated, linked to findings, scored with CVSS v4.0, assigned SLA deadlines, approved into client-ready PDF reports, and handed off to **Resolve** as an immutable `rescore-remediation/1` task bundle.

<p align="center">
  <img src=".github/assets/login.png" width="900" alt="Rescore sign-in page with email authentication and light/dark theme toggle" />
</p>

## What it does

Rescore organizes work by **Organization -> Client -> Engagement**, automatically provisioning a default workspace for new accounts so assessors can start importing evidence right away.

### 1. Evidence import from Research

Assessors upload JSON evidence exports produced by Research directly into an engagement. Rescore validates the bundle, deduplicates logs by content hash and source ID, records an immutable import batch receipt, and queues every imported log for triage.

<p align="center">
  <img src=".github/assets/imports.png" width="900" alt="Rescore Imports view showing Research JSON upload and immutable import batch history" />
</p>

### 2. Evidence queue and triage

Imported logs appear in a filterable evidence queue (`UNTRIAGED`, `KEPT`, `DISMISSED`). Assessors inspect each log's command output, target, and notes, set its disposition, and promote confirmed issues into formal findings while preserving provenance links back to the original `sourceLogId` values.

<p align="center">
  <img src=".github/assets/evidence.png" width="900" alt="Rescore Evidence queue showing imported Research logs ready for triage and promotion to findings" />
</p>

### 3. Finding authoring, CVSS v4.0, and lifecycle

Findings move through a strict server-enforced workflow (`DRAFT -> IN_REVIEW -> FINALIZED`, or `WITHDRAWN`). Every finding carries an affected `assetRef`, description, impact, remediation guidance, linked evidence logs, standard references (`CVE`, `CWE`, `OWASP`), an automatic **CVSS v4.0** score and severity rating, priority overrides with mandatory rationale, and SLA due dates derived from severity policy.

<p align="center">
  <img src=".github/assets/findings.png" width="900" alt="Rescore Findings workspace listing active security findings with CVSS v4.0 scores, severity badges, and statuses" />
</p>

<p align="center">
  <img src=".github/assets/finding-detail.png" width="900" alt="Rescore Finding detail page showing CVSS v4.0 vector calculation (9.3 CRITICAL), CWE-89 reference, and finalized lifecycle state" />
</p>

| Status | Allowed transitions | Requirements |
|---|---|---|
| `DRAFT` | `IN_REVIEW`, `WITHDRAWN` | Title, asset reference, description, impact, remediation, and linked evidence |
| `IN_REVIEW` | `FINALIZED`, `DRAFT`, `WITHDRAWN` | CVSS v4.0 assessment and SLA deadline required before finalizing |
| `FINALIZED` | `WITHDRAWN` | Immutable content; eligible for PDF reports and remediation exports |

### 4. Approved PDF reports and remediation handoff to Resolve

Once findings are finalized, assessors generate a structured assessment report (executive summary, scope, methodology, limitations, and finalized findings), approve it, and download a formatted **PDF report** (`OpenHTMLtoPDF`).

To hand off remediation work to engineering teams, Rescore generates a SHA-256-digested **`rescore-remediation/1` JSON export** containing finalized findings, CVSS v4.0 metadata, remediation guidance, and UTC SLA deadlines, ready for direct import into [Resolve](https://resolve.weilong.dev).

<p align="center">
  <img src=".github/assets/reports.png" width="900" alt="Rescore Reports view showing approved PDF assessment reports ready for download" />
</p>

<p align="center">
  <img src=".github/assets/exports.png" width="900" alt="Rescore Remediation Exports view showing rescore-remediation/1 bundles ready for Resolve handoff" />
</p>

## Architecture

Rescore separates its React and Vite SPA (`frontend/`) from its Spring Boot REST API (`backend/`), served under a single origin via nginx and an optional Caddy HTTPS proxy.

```mermaid
flowchart TD
    Browser["Browser\nReact SPA (Vite + Tailwind)"] -->|"same-origin HTTPS"| Proxy
    Proxy["Caddy (optional TLS profile) or host proxy\nautomatic HTTPS, SPA + /api routes"] --> Frontend["Frontend container\n(nginx, non-root)"]
    Proxy --> Backend["Backend (Spring Boot)\nSpring Security (session + CSRF)\nJDBC, Flyway, CVSS v4.0 Engine"]
    Backend --> DB[("PostgreSQL 16")]
```

## Tech stack

| Area | Technology |
|---|---|
| Backend | Spring Boot 4.1.2, Java 21, Maven, Spring JDBC |
| Persistence | PostgreSQL 16, Flyway migrations |
| Security | Spring Security, `HttpOnly`/`Secure`/`SameSite=Lax` session cookies, CSRF header token, BCrypt, mutation/auth rate limiting |
| Scoring and reporting | Native CVSS v4.0 calculator, OpenHTMLtoPDF (PDF reports), Jackson (`rescore-remediation/1` JSON) |
| Frontend | React 18.3, Vite 6.4, TypeScript 5.9, Tailwind CSS 3.4 |
| Containers and TLS | Multi-stage non-root Docker images (digest-pinned), optional Caddy HTTPS profile |
| CI/CD | GitHub Actions with PostgreSQL integration tests, Vitest + Playwright checks, Semgrep SAST, Trivy (FS + container scans), SSH CD |

## Security

- **Organization-scoped isolation**: Every client, engagement, evidence item, finding, report, and export query is scoped to the authenticated user's `organization_id` on the server.
- **Anti-enumeration auth and rate limiting**: Registration returns a generic `202 Accepted` without revealing existing emails, login returns a single generic failure, and `SessionMutationGate` throttles auth and mutation traffic (`429 Too Many Requests`).
- **CSRF and browser defenses**: Synchronizer CSRF tokens (`X-CSRF-Token`) are required on all state-changing requests. Nginx serves strict Content Security Policy, `X-Frame-Options: DENY`, and `server_tokens off`.
- **Immutable provenance**: Imported Research payloads, finalized findings, approved reports, and remediation exports store SHA-256 digests so silent tampering is rejected.

## Running it locally

Docker and Docker Compose are the only prerequisites:

```bash
# 1. Configure environment variables
cp .env.example .env
# Edit .env and set POSTGRES_PASSWORD and APP_SESSION_SECRET

# 2. Start PostgreSQL, backend, and frontend
docker compose --profile app up --build
```

- Frontend: `http://127.0.0.1:5173`
- Backend API: `http://127.0.0.1:8080`
- PostgreSQL: `127.0.0.1:5432`

For direct local development, run `docker compose up -d db`, then `mvn spring-boot:run` in `backend/` and `npm install && npm run dev` in `frontend/`.

## Production HTTPS

Enable the opt-in Caddy `tls` profile in `.env` on your deployment host:

```dotenv
APP_ENABLE_TLS=true
APP_DOMAIN=rescore.example.com
ACME_EMAIL=admin@example.com
```

```bash
docker compose -f docker-compose.yml -f docker-compose.prod.yml --profile app --profile tls up -d --build
```

If an external host proxy handles TLS, keep `APP_ENABLE_TLS=false` and route `/api/*` unchanged to the loopback backend port and all other paths to the frontend nginx container.

## Continuous integration

Every push runs backend JUnit/PostgreSQL tests, frontend ESLint/TypeScript/Vitest/Vite builds, Semgrep SAST, Trivy dependency and container image vulnerability scans, and SSH host-key pinned deployment on `main`.

## Project layout

| Path | Description |
|---|---|
| `backend/` | Spring Boot API, CVSS v4.0 engine, PDF report generator, Flyway migrations, tests |
| `frontend/` | React 18 + Vite 6 + TypeScript + Tailwind CSS SPA |
| `contracts/` | JSON schema specifications for Research import and `rescore-remediation/1` export |
| `docker-compose.yml` / `docker-compose.prod.yml` | Development and production Compose stacks |
| `Caddyfile` | Optional production HTTPS proxy and security headers |
| `.env.example` | Documented environment template |
| `.github/workflows/` | CI/CD pipeline (tests, Semgrep, Trivy, container scans, SSH CD) |
