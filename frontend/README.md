# Rescore client (Session 06 provisional shell)

React18/Vite6/TypeScript/Tailwind3.4, built as a protected route shell. It does not create accounts, authenticate anybody, import Research evidence, authorize data or override the server.

Run `npm install`, `npm run build`, `npm run test` under Node22. Network installation, browser E2E and production deploy have not been accepted. The backend default-denies all routes except GET /api/health. /api/session and /api/session/logout are proposed adapter paths, not implemented endpoints: unauthenticated/error UI is expected until owner approves a secure account, cookie/CSRF and tenant service. No mock login or localStorage role. Authenticated empty queues are a future verified integration, not a claim that imports exist. Use `frontend/.env` for no secrets; no auth secrets are compiled into Vite. Production rollout needs actual lockfile, audits, accessibility and HTTP/browser tests.

Rollback: remove frontend/ and added frontend CI steps. No database schema change or producer ID rewrite.
