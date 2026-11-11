# Session 06 accessible client shell contract v0 (JR-057–060)

Date 2026-11-11T12:46:28.442Z, **PROVISIONAL ONLY**. Original Phase03 required React/Vite router with authenticated user session, protected routes, loading/error states, focus order and responsive navigation. Baseline from Suite Master Spec React18, Vite6, TypeScript and Tailwind CSS3.4; frontend absent before JR058. Sign-in, tenant-sharing/privacy and cookie policy are not owner-approved. No unprotected import/audit route will be enabled.

## Client security and session contract (not production-approved)

- `GET /api/session`, `credentials:'same-origin'`, `cache:'no-store'`; successful JSON shape proposed `{ authenticated:true, displayName:string, csrfToken:string }`, where displayName is printable, nonempty and length bounded, csrfToken is server-issued for same session. Must not trust localStorage, URL/fragment role, hidden nav button or self-asserted organizationId. Backend must authenticate and authorize every record independently; proposed result is UI display state only.
- 401, 403 and 404 are **unauthenticated**; no evidence, report or finding data displayed, deep links go to /login. Network/5xx, bad JSON or unexpected shape are **error**, with accessible retry, never silently assume signed in. Abort in-flight request on unmount. Loading screen has role=status. Client does not infer membership or grant permissions from displayName.
- `POST /api/session/logout` with same-origin cookie and `X-CSRF-Token` from authenticated server result. On confirmed HTTP 204 only, transition to unauthenticated and navigate /login. On missing CSRF, failed network or non-204 response, retain defensive UI state and show visible alert; never claim the server revoked session when it did not. Route does not exist today, so production logout is unavailable.
- /login is an accessible informational screen pending owner-approved login/invite route. **No mock successful login, hardcoded credentials, localStorage token or fake auditor authority.** A future signed login flow will be integrated separately. Protected paths /evidence, /findings, /reports are shells with empty-state text, not real CRUD or customer data.

## Accessibility and responsive behavior

- Semantic header, nav, main and h1. Skip-to-content link first keyboard focus. Visible focus indicator; adequate contrast and spacing; nav items readable in narrow viewports. Main includes tabIndex -1 for programmatic focus, and route changes focus heading or main in client shell. Live region for loading and error, alert role on denied/logout/network errors.
- Unknown routes show non-sensitive 404. Deep link without authenticated server response redirects or gives an error, never renders private data. Server-provided display string is rendered only as escaped React text; no dangerous HTML. No raw source evidence in shell.
- Positive fixture: authenticated server reply, protected empty queue, keyboard nav, logout 204. Negative fixture: unauthenticated 401/403, malformed 200, network failure, denied deep link, refused logout. Browser, mobile and screen-reader acceptance is pending automated/manual validation and production auth route.

## Acceptance, owner debt and rollback

`fixtures/session-06-ui-cases.json` is synthetic expectation not a real backend contract. Tests in JR059/060 must distinguish mocked DOM from true browser/HTTP. Build via Node22 `npm install`, `npm run test`, `npm run build` and Java Maven previous regression; future lockfile and dependency security scan must be required before release. Signoff pending DEC-2026-04/06, identity/cookie origin/membership, branded navigation, login/recovery, DB/tenant, full keyboard/mobile/browser test. Rollback frontend/ subtree only, no backend authentication or migration altered.

Reference documentation inspected 2026-11-11: https://v6.vite.dev/guide/ , https://github.com/vitejs/vite-plugin-react/blob/main/packages/plugin-react/CHANGELOG.md , https://www.npmjs.com/package/vite?activeTab=versions , https://www.npmjs.com/package/react-router?activeTab=versions .
