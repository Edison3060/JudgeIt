# JudgeIt

> **2026-11-02 REBASELINE:** This document preserves July context. Only scaffolding / Slice 0 exists. Do not interpret the planned backend, frontend, auth, dashboards or imports as working features. Choose supported dependency versions when implementation starts, not from this archived July README. See [suite research](../../Suite%20-%20Research%20Refresh%202026-11-02.md), [implementation roadmap](../../Suite%20-%20Modernization%20Roadmap.md).

JudgeIt is the judgment layer of a four-app cybersecurity suite. An auditor ingests the raw evidence pack captured by a pentester in PLogIt, promotes that raw activity into formal findings, scores each finding by severity, attaches references, writes the client report, and assigns remediation deadlines. JudgeIt then hands a curated, scored, actionable file of remediation tasks to the blue team tool, PatchIt, which picks up exactly where JudgeIt left off.

The suite is built around a one-way pipeline. Each app does one job for one user, owns its own database, and connects to the next app only through a single exported JSON file. Nothing flows backward.

```
PLogIt (capture)  ->  JudgeIt (judge)  ->  PatchIt (fix)  ->  GaugeIt (understand)
evidence-pack.json     remediation-tasks.json   posture-metrics.json
```

JudgeIt sits second in the pipeline. It ingests the `evidence-pack.json` produced by PLogIt and produces the `remediation-tasks.json` that PatchIt consumes. JudgeIt does not capture raw activity (that is PLogIt's job), and it does not fix anything (that is PatchIt's job).

## Project status

JudgeIt is in the scaffolding phase. The repository currently holds only the infrastructure and configuration layer: Docker Compose for local development and production, a CI pipeline with Semgrep and Trivy as blocking gates, environment templates, and the planning documents that live outside the repo. There is no application code yet. The Spring Boot backend and the React frontend are built slice by slice once the product spec is reviewed and locked.

The product spec and the build plan live in `Project Info/` outside this repository, so the repo itself reads as a normal product to anyone who clones it.

## Running it locally

Docker and Docker Compose are the only things you need installed. Java and Node both run inside the build, once the application code exists.

```bash
# 1. Configure the environment
cp .env.example .env
# edit .env: set POSTGRES_PASSWORD and APP_SESSION_SECRET

# 2. Start Postgres only (the app code does not exist yet)
docker compose up -d db

# 3. Once the backend and frontend are built (Slice 1 and Slice 2), start the full stack
docker compose --profile app up --build
```

The frontend will be served at http://localhost:5173, the API at http://localhost:8080, and Postgres listens on 5432. A seed user is created in the dev profile for immediate login. `.env.example` documents every configuration key.

## Continuous integration

Every push runs a GitHub Actions pipeline. The backend job builds and tests with Maven once `backend/pom.xml` exists. The frontend job installs dependencies, lints with ESLint, and builds with Vite once `frontend/package.json` exists. Two security scanners run on every push and can fail the build: Semgrep with the default, OWASP Top Ten, and secrets rulesets, and Trivy across dependencies, secrets, and misconfiguration at high and critical severity. All GitHub Actions are pinned to full commit SHAs, not mutable tags, to avoid supply-chain risk.

There is no automated deploy step. Deployment (domain, TLS, server provisioning) is environment-specific and is done by whoever hosts the project. The production Docker Compose file and the Caddy template are included so a deployer has the tooling ready.

## Tech stack

The stack mirrors the rest of the suite for consistency.

| Area | Technology |
|---|---|
| Backend | Spring Boot 3.5.16, Java 21, Maven |
| Persistence | Spring Data JPA, Hibernate, PostgreSQL 16, Flyway |
| Security | Spring Security, session cookies (httpOnly, Secure, SameSite), CSRF token, BCrypt |
| Frontend | React 18, Vite 6, TypeScript, Tailwind CSS 3.4 |
| Containers | Docker multi-stage builds, non-root images |
| Proxy and TLS | Bring your own reverse proxy (Caddy template included, Nginx works too). Let's Encrypt for TLS. |
| CI/CD | GitHub Actions with Semgrep and Trivy, both blocking |

## Project layout

| Path | What lives there |
|---|---|
| `backend/` | Spring Boot backend (built in Slice 1 onward) |
| `frontend/` | React plus Vite frontend (built in Slice 2 onward) |
| `.github/workflows/ci.yml` | CI pipeline (Semgrep and Trivy, blocking) |
| `docker-compose.yml` | Local development stack |
| `docker-compose.prod.yml` | Production override (loopback ports, optional Caddy) |
| `Caddyfile` | Optional Caddy template for reverse proxy and automatic TLS |
| `.env.example` | Documented configuration keys |

## About this project

JudgeIt is part of a four-app cybersecurity suite. The suite design, the pipeline, and the shared rules are documented in `Suite - Master Spec.md` at the workspace root. The open design work that is not yet scoped lives in `Suite - To Be Scoped.md` at the same level.
