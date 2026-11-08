# JR-037 API v1 / safe-error contract (provisional, non-routable)

Date 2026-11-08, original Phase02 JR-036–040. **IN REVIEW**: provisional technical convention, no owner-signed full public API/auth/privacy schema. Reference DEC-2026-10. Existing public `GET /api/health` remains backward-compatible unversioned `{"status":"UP"|"DOWN"}`. All other HTTP endpoints remain denied until future authentication/tenant/CSRF gates. No new public data routes introduced.

## JSON shape and bounded inputs

- Versioned future application representation `{"version":"v1","data":T,"error":null}` for success and `{"version":"v1","data":null,"error":{"code":"...","message":"..."}}` for error. Exactly one of data or error is present; stable JSON field names, case-sensitive literal `v1`. Bounded neutral messages, never exception details, SQL, stack traces, filesystem paths, credentials or customer record identifiers.
- `ApiErrorKind` restricted enum: BAD_REQUEST (400; malformed JSON/query/body), UNAUTHENTICATED (401; missing valid authentication once auth exists), FORBIDDEN (403; permission denied/default bootstrap deny), NOT_FOUND (404; absent/hidden object), CONFLICT (409; duplicate/optimistic concurrency), UNPROCESSABLE_ENTITY (422; valid syntactic request with semantic failure). The code is stable, not arbitrary client input. Unexpected exceptions map to sanitized 500 INTERNAL_ERROR, not an internal message.
- `PageBounds`: zero-based `page`, range 0–100000; `size`, range 1–100; finite offset checked with exact arithmetic; `total` nonnegative. Above bounds is BAD_REQUEST. No client-selected unlimited lists.
- Untrusted JSON bodies capped at **1,048,576 UTF-8 bytes** and disallow unknown enum members; invalid payload rejected as BAD_REQUEST (400), not echoed. Semantic validation such as impossible source linkage produces UNPROCESSABLE_ENTITY (422) when an eventual authorized handler invokes the validation layer.
- Existing Spring Boot security filter denies protected traffic before controller validation; these API conventions do not create public access. 401 is a **future auth convention**, not currently observed from GET `/api/private` (bootstrap returns 403); tests must explicitly distinguish.

## Fixtures/expected outcomes

`fixtures/api-v1-positive.json`: synthetic successful v1 envelope, page/size 0/20; parsed and serialized without losing fields. `fixtures/api-v1-invalid.json`: extra-large UTF-8 body, unknown enum `SUPERADMIN`, negative page, size 101, orphan semantic reference, and accidental exception message leak: each must be classified with safe code/status while unauthorized HTTP remains denied. No genuine producer JSON or customer payload included.

## Deferred release controls

API docs/OpenAPI publication, role-grant/authenticated API, tenant authorization, CSRF and request size limits at the actual ingress, validation of every real endpoint, cross-origin policy and product semantics remain future phases. This contract does **not** certify production secure error handling. OpenAPI fixture here is a self-contained offline contract only until routed endpoints exist. Roll back via Git revert; no database schema or endpoint state altered.
