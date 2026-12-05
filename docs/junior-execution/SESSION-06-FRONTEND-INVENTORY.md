# Session 06 JR-056: accessible application shell source inventory

2026-11-11T12:44:59.365Z UTC, reviewed by Builder Lead, branch work/judgeit-phase-03 @ aca2f26b76023152cea024b631e0cd34ce349114 (stacked PR #3, not accepted). Source checked: recursive GitHub tree, backend/security/BootstrapSecurity.java, SessionRegistry.java, TenantGuard.java, backend/pom.xml, planning suite master spec, JudgeIt Product Spec, SESSION-05-SECURITY-CONTRACT.md and original Phase03 JR-056–060 roadmap.

**Present:** Java21 Boot4.1.2 health-only backend; isolated BCrypt/session and tenant guard classes; no owner-approved production login, HTTP session identity or CSRF token endpoint. Security denies all non-health requests. Phase03 workflow runs Maven/PostgreSQL16, not frontend build, keyboard or browser tests.

**Absent:** `frontend/`, `src/App.tsx`, `src/pages/Login.tsx`, `src/components/AppShell.tsx`, package manifests, React router, TypeScript, Vite build, accessible status/live region, skip link, responsive navigation, session fetch adapter, protected route tests, and browser sign-in/sign-out. These proposed files must be created. No dummy logged-in role may authorize a real route.

**Owner gates:** DEC-2026-04/06 classification, tenant rule and production identity; owner approval for signup/invite, cookie origin/domain and SameSite, session API shape, client-brand/accessibility UX, actual browser mobile tests. Recommendation: React18/Vite6/TypeScript as specified by suite; pin compatible minor versions, use `fetch('/api/session', {credentials:'same-origin'})` as non-authorizing client display signal, protect routes by session response and preserve backend default deny. Sign-in form should state unconfigured, not accept/store credentials; no fake role, token or localStorage authentication. Signed login/out remains pending JR041–045 and real client E2E under owner policy.

**Research:** official Vite6 guide https://v6.vite.dev/guide/ (Node 18/20/22 support), official plugin React 4.7.0 release notes https://github.com/vitejs/vite-plugin-react/blob/main/packages/plugin-react/CHANGELOG.md, npm Vite6 release metadata https://www.npmjs.com/package/vite?activeTab=versions, React Router v6 release channel https://www.npmjs.com/package/react-router?activeTab=versions ; accessed 2026-11-11. Chosen versions in JR057 must be tested with Node22 in CI; do not assume current latest Vite8 matches suite baseline. **This inventory is source inspection only, not a tested browser.**

**Rollback:** delete only this documentation; no SQL, customer evidence or app behavior touched.
