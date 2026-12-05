# Session 06 request protection contract, v0 (provisional, owner approval pending)

Date 2026-11-11T12:39:13.991Z. Scope: JR-052–055; Java21 Spring Boot4.1.2 implementation under `backend/src/main/java/io/muzoo/ssc/judgeit/security`. This is an isolated test-only capability, NOT a production HTTP/API or policy approval. Source inventory: SESSION-06-INVENTORY.md, existing SessionRegistry and BootstrapSecurity. Do not enable login/import routes, update a production migration, or assume PLogIt/PatchIt schema changes.

## Ordered checks and expected result

| Check | Provisional rule | Denied response of future API (not yet implemented) |
|---|---|---|
| Authenticate | Resolve 43-character random session handle against server registry, no client-supplied UUID | generic 401 UNAUTHENTICATED |
| Rate | Before parsing, per resolved trusted (organizationId,userId) 8 attempts in sliding one-minute fixed window, 10,000 distinct actor cap; including failed CSRF probes | 429 RATE_LIMITED |
| CSRF | Same-session double-submit independent token derived by HMAC-SHA256 using runtime random key, accepted only with current active session, constant-time compare; never persist secret in localStorage or logs | 403 CSRF_INVALID |
| Method | POST/PUT/PATCH/DELETE only; no privilege granted by guard, tenant/business authorization remains mandatory separately | 400 METHOD_NOT_ALLOWED |
| Payload | JSON application/json up to 1MiB or upload application/octet-stream up to 2MiB; check declared length and actually streamed bytes at most limit+1; malformed/mismatched lengths rejected | 413 PAYLOAD_TOO_LARGE or 400 LENGTH_MISMATCH / UNSUPPORTED_MEDIA_TYPE |
| Error/state | Reject before any persistence or handler side effects. Caller may handle only completed validated bytes. No partial import. | stable code, no evidence disclosure |

Session rotation/revocation invalidates CSRF tokens, as the derived token is bound to active session handle. Missing token, altered token, wrong session and expired handle deny. Rate counters are in memory and not distributed; request/response transport, Origin checks, HSTS, cookie flags, real upload type scanning/AV, disk spool, multipart, configured reverse-proxy limits, tenant-grants, RBAC, dynamic quotas, clustering and production durable account/session remain unbuilt. This class must not be mistaken for production CSRF defense: Spring Security's HTTP CSRF filter remains applicable when actual endpoints are approved and wired, with same-origin enforcement and cookie-bound session semantics. Current default-deny HTTP policy is unchanged.

## Synthetic contract fixtures

`fixtures/session-06-request-cases.json` records expected decisions for issued and rotated test tokens, over-limit rates, false Content-Length, huge JSON/upload and wrong media type. Password/token values are never saved. Test harness should use mutable clock, runtime SecureRandom and isolated SessionRegistry; positive and negative JUnit, plus optional test-only HTTP proof. These tests are not production HTTP/browser, auth/tenant persistence or real upload scans.

## Decisions / rollback / acceptance

Chosen: reversible no-route Java guard with narrow 1MiB JSON/2MiB raw file limit and 8/min actor budget. Alternatives rejected: disable Spring CSRF globally, trust client ID/role, expose anonymous upload, rely on declared Content-Length only, permit unlimited memory buffering, or introduce an unaudited production exception endpoint. Privileged authorizations remain independently enforced by trusted membership and persisted tenant scopes. Owner must sign cookie origin/SameSite/domain, upload MIME/scanner/retention, quota and error mapping before production. Remove `SessionMutationGate`, its fixtures/tests and this contract to roll back, no migration.
