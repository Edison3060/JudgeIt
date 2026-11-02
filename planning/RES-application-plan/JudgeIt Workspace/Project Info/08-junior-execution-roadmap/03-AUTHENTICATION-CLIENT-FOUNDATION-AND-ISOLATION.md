# Phase 03 — Authentication, client foundation and isolation

**Prerequisite:** Phase 02 signed off. **Exit gate:** Provide browser shell, session security and reproducible tenant-scoped HTTP tests.

**Important:** JudgeIt currently has planning docs and limited Compose/Caddy scaffolding, **no backend/frontend application source**. All below are future work. Paths labeled proposed do not exist yet; settle product/contract decisions before implementing them.

### JR-041 — Confirm Auth and session service prerequisites

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/security, web/AuthController.java and frontend/src/lib/auth.ts` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `proposed backend/src/main/java/io/muzoo/ssc/judgeit/security, web/AuthController.java and frontend/src/lib/auth.ts`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** A hidden button, guessed userId or localStorage role is never authoritative.

### JR-042 — Specify Auth and session service contract

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/security, web/AuthController.java and frontend/src/lib/auth.ts` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: Approve signup/invite and session rules; hash credentials and bind identity to authenticated server session. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** A hidden button, guessed userId or localStorage role is never authoritative.

### JR-043 — Implement Auth and session service slice

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/security, web/AuthController.java and frontend/src/lib/auth.ts` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `proposed backend/src/main/java/io/muzoo/ssc/judgeit/security, web/AuthController.java and frontend/src/lib/auth.ts` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** A hidden button, guessed userId or localStorage role is never authoritative.

### JR-044 — Demonstrate Auth and session service valid flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/security, web/AuthController.java and frontend/src/lib/auth.ts` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: Sign in, refresh session, revoke and log out using a real browser session. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** A hidden button, guessed userId or localStorage role is never authoritative.

### JR-045 — Reject Auth and session service hostile or failure flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/security, web/AuthController.java and frontend/src/lib/auth.ts` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: Invalid password, expired session and reused cookie produce 401 without data leakage. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** A hidden button, guessed userId or localStorage role is never authoritative.

### JR-046 — Confirm Tenant authorization middleware prerequisites

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/security/TenantGuard.java and repository queries` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `proposed backend/src/main/java/io/muzoo/ssc/judgeit/security/TenantGuard.java and repository queries`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** A hidden button, guessed userId or localStorage role is never authoritative.

### JR-047 — Specify Tenant authorization middleware contract

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/security/TenantGuard.java and repository queries` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: All source evidence, findings and exports are authorized by authenticated tenant membership and record ownership. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** A hidden button, guessed userId or localStorage role is never authoritative.

### JR-048 — Implement Tenant authorization middleware slice

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/security/TenantGuard.java and repository queries` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `proposed backend/src/main/java/io/muzoo/ssc/judgeit/security/TenantGuard.java and repository queries` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** A hidden button, guessed userId or localStorage role is never authoritative.

### JR-049 — Demonstrate Tenant authorization middleware valid flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/security/TenantGuard.java and repository queries` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: Tenant A auditor can read A findings while tenant B records remain absent. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** A hidden button, guessed userId or localStorage role is never authoritative.

### JR-050 — Reject Tenant authorization middleware hostile or failure flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/security/TenantGuard.java and repository queries` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: Tampered tenantId, sequential object ID and foreign UUID cannot access B. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** A hidden button, guessed userId or localStorage role is never authoritative.

### JR-051 — Confirm CSRF, rate and upload controls prerequisites

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/security, web and HTTP test fixtures` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `proposed backend/src/main/java/io/muzoo/ssc/judgeit/security, web and HTTP test fixtures`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** A hidden button, guessed userId or localStorage role is never authoritative.

### JR-052 — Specify CSRF, rate and upload controls contract

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/security, web and HTTP test fixtures` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: Mutation endpoints require correct CSRF/session, bounded JSON/upload size and per-actor rate limits. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** A hidden button, guessed userId or localStorage role is never authoritative.

### JR-053 — Implement CSRF, rate and upload controls slice

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/security, web and HTTP test fixtures` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `proposed backend/src/main/java/io/muzoo/ssc/judgeit/security, web and HTTP test fixtures` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** A hidden button, guessed userId or localStorage role is never authoritative.

### JR-054 — Demonstrate CSRF, rate and upload controls valid flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/security, web and HTTP test fixtures` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: Legitimate browser POST/PUT with token succeeds under configured limits. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** A hidden button, guessed userId or localStorage role is never authoritative.

### JR-055 — Reject CSRF, rate and upload controls hostile or failure flow

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/judgeit/security, web and HTTP test fixtures` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: Missing CSRF, large payload and high-rate import are denied without DB changes. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** A hidden button, guessed userId or localStorage role is never authoritative.

### JR-056 — Confirm Accessible app shell prerequisites

- **Where:** `proposed frontend/src/App.tsx, pages/Login.tsx and components/AppShell.tsx` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Read the named product spec, open decisions and owning folder `proposed frontend/src/App.tsx, pages/Login.tsx and components/AppShell.tsx`. Enumerate the dependencies and the current unbuilt/implemented state. Do not claim a file exists because a handoff describes it.
- **Pass / evidence:** A source inventory, decision owner and explicit list of missing prerequisites are attached. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** A hidden button, guessed userId or localStorage role is never authoritative.

### JR-057 — Specify Accessible app shell contract

- **Where:** `proposed frontend/src/App.tsx, pages/Login.tsx and components/AppShell.tsx` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Write a reviewable typed contract and acceptance fixture reflecting: React/Vite router has protected routes, loading/error states, focus order and responsive navigation. Mark any unresolved tenancy, schema or privacy choice BLOCKED pending owner approval.
- **Pass / evidence:** Approved interface/schema or exact signed decision exists with positive and negative fixtures. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** A hidden button, guessed userId or localStorage role is never authoritative.

### JR-058 — Implement Accessible app shell slice

- **Where:** `proposed frontend/src/App.tsx, pages/Login.tsx and components/AppShell.tsx` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** After the decision gate, create the smallest service, migration, HTTP route or UI at `proposed frontend/src/App.tsx, pages/Login.tsx and components/AppShell.tsx` needed to satisfy the approved contract. Add clear ownership and rollback guidance.
- **Pass / evidence:** Source builds; responsibility stays with its single owning component, and a reviewer can name every changed path. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** A hidden button, guessed userId or localStorage role is never authoritative.

### JR-059 — Demonstrate Accessible app shell valid flow

- **Where:** `proposed frontend/src/App.tsx, pages/Login.tsx and components/AppShell.tsx` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Exercise the complete normal scenario on isolated synthetic data: Auditor can sign in, reach empty evidence queue, navigate and sign out on keyboard/mobile. Verify persistence, API response and client interpretation if applicable.
- **Pass / evidence:** Observed result matches the specified case with exact command, fixture and output, not a screenshot alone. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** A hidden button, guessed userId or localStorage role is never authoritative.

### JR-060 — Reject Accessible app shell hostile or failure flow

- **Where:** `proposed frontend/src/App.tsx, pages/Login.tsx and components/AppShell.tsx` (proposed locations require creation/approval; existing files should be verified).
- **Do exactly:** Prove this invalid/race case is handled: Unauthorized deep link and network failure display safe accessible fallback. Repeat after any fix and check for unintended state or data disclosure.
- **Pass / evidence:** Negative test rejects safely, records a stable error and leaves existing state intact. Keep Git SHA, migration version, command/API request, expected/actual and reviewer in the tracker.
- **Mistake to avoid:** A hidden button, guessed userId or localStorage role is never authoritative.

## Phase exit and rollback

Provide browser shell, session security and reproducible tenant-scoped HTTP tests. Re-run affected prior phase tests; write an approved handoff with schema changes, failure cases and recovery path. Do not bypass a pending decision by guessing.
