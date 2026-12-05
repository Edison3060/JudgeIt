# Session 06 JR-051 / JR-056 inventory baseline

Snapshot 2026-11-11T12:37:27.730Z, work/judgeit-phase-03 @ faac8dd1039fa02f56e5de3b38aee6ac902fb402, inspected directly with GitHub tree and fetch_file. Reviewer: Builder Lead; no live credentials, production evidence or sibling repo write.

## JR-051 server controls

Present: backend Java21 Spring Boot4.1.2 Maven; Spring Security default-deny GET health only in security/BootstrapSecurity.java; security/SessionRegistry.java creates expiring/revoking server tokens; security/TenantGuard.java checks active membership; backend/src/main/resources/application.yml and phase03 workflow with PostgreSQL16 CI. No public auth/mutation/import controller, no configured Spring CSRF browser session, rate limiter, multipart parser/size boundary, per-stream hard cap, CSRF token transport, login lockout or authenticated HTTP tests. Current stateless security remains a blocker for real browser mutations, so positive/hostile 2xx/4xx scenarios require synthetic test harness until product approval.

Owner: product/privacy security authority for invite/login, cookie SameSite/domain, token transport, quota, accepted file type/scanning, upload retention, exact 413/429 error behavior, DEC-2026-04/06. Recommendation: isolated testable per-session guard, conservative byte and actor quotas and denyAll in production. Do not persist raw PLogIt evidence or export PatchIt data here. Later real ingress, persistence, distributed rate storage, CSRF auth and cross-node tests remain gated.

## JR-056 frontend ahead-of-time inventory

Active tree has no frontend directory or React/Vite package manager metadata. Previous SESSION-05-SECURITY-CONTRACT defines intended HttpOnly cookie but no authenticated /api/session, /api/login, /api/logout, membership store, CSRF endpoint or approved UI session shape. Plan for guarded shell with honest unauthenticated/network-error fallbacks, no fake login, role/token localStorage or production auth bypass; browser/mobile tests remain mandatory.

Verification: GitHub API recursive tree and fetch_file, actual observed source. This inventory is not test execution. Rollback docs-only commit.
