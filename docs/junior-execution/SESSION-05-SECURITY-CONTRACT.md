# Session 05 authentication and tenant security contract (provisional, not approved)

Status: `judgeit.auth.s05.v0`, replaceable local-only engineering contract, 2026-11-09. Original Phase03A JR-042/047, subject to privacy/product owner signature. Implement in isolated backend classes without public authentication, evidence or finding routes. No normal Flyway migration is authorized by this document.

## Identity, credentials and session lifecycle

- Trusted account identity is a server-resolved immutable `userId` UUID and `organizationId` UUID, never an ID posted by the browser. Production account directory, signup/invitation, account recovery, MFA, lockout and membership policy are **not approved**; no seeded default account or self-signup.
- Credential verification is delegated to Spring Security `BCryptPasswordEncoder`, stored as a salted BCrypt hash (never plaintext); generic failure for absent, disabled or wrong-password identity, never reveal if email/login exists. The synthetic test directory is not persistence.
- Server session registry issues cryptographically random 32-byte opaque bearer handles and stores **SHA-256 digests**, not raw handles, under a finite 30-minute default TTL. Lifecycle: sign-in → resolve → rotate/refresh (invalidates old handle) → revoke/logout (invalidates handle). Failed, expired, replayed, or malformed handles fail closed. Entries are memory-only for synthetic isolated verification, NOT multi-instance production storage or an approved browser cookie integration.
- Intended future browser cookie: `HttpOnly`, `Secure`, explicit `SameSite`, no tokens in localStorage, server-enforced CSRF for mutations, rotate on login/privilege change and logout. Exact cookie domain, browser idle/absolute expiry, CSRF route, login rate limits and persistence backing require signed approval. JR-051–055 owns live CSRF/rate/upload controls; JR-056–060 browser shell.
- Future HTTP convention only: unauthenticated 401 with generic error; authenticated out-of-scope 403/404 without foreign row disclosure. Existing `BootstrapSecurity` still returns 403 for all non-health routes and **must not be changed to pretend the HTTP implementation exists**.

## Tenant-scoped access proposal

- `TenantGuard` must resolve the session, use a server-controlled active membership resolver and `AccessPolicy` action matrix, verify identity organization matches membership organization and resource organization, then require explicit client and engagement grants. Ignore user-supplied tenantId and guessed sequential IDs for authorization; repository queries must also scope organization/client/engagement to prevent IDOR and race bypass.
- Resource identity is resolved from actual stored tenant-owned record, not from a client-controlled ownership claim. Exact owner-approved record-sharing rules, membership table and production DB filters pending DEC-2026-04/06. CI-only domain V2 is not production tenant schema.
- Fixtures (synthetic): organization A `11111111-1111-4111-8111-111111111111`, client A `aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa`, engagement A `bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbbb`; organization B `22222222-2222-4222-8222-222222222222`, client B `cccccccc-cccc-4ccc-8ccc-cccccccccccc`, engagement B `dddddddd-dddd-4ddd-8ddd-dddddddddddd`. Local role auditor has A grants only. A READ_SOURCE_EVIDENCE succeeds, foreign B and mismatched client/engagement are denied. Handles are generated per test, not persisted fixture secrets.

## Acceptance and rollback

- JR-044 expected synthetic sign-in/resolve/refresh/revoke with real session transport; initial test-only service may pass unit tests but **real browser, persistent store and HTTP** remain IN REVIEW. JR-045 wrong password, expiry, old handle and malformed token must fail generically; HTTP 401 and leak scan remain IN REVIEW until route integration.
- JR-049/JR-050 synthetic allowed A, denied B, tampered identifier and guessed ID cases pass guard tests but **real authenticated SQL/HTTP** remain IN REVIEW. No live import, finding or export controllers can be enabled by this provisional code.
- Exact reproducible command after tests are added: `mvn -B -ntp -f backend/pom.xml verify` with isolated PostgreSQL16 as used by `.github/workflows/phase-02-checks.yml`; isolated JDK test script may additionally run. Reviewer: Builder Lead (engineering), privacy/product owner **pending** (policy).
- Rollback: revert optional `security/session/` and `TenantGuard` plus tests/fixtures. No migration, customer account, production session or source evidence is altered.
