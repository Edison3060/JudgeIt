# Session 11 finding authoring contract (provisional)

The server generates a finding UUID independently of source UUIDs and request keys. FindingIdentity retains the organization/client boundary from V2. A draft additionally records its authoring engagement and issuer for exact-scope access. Existing V2 fixture findings retain their identity and links. They have no inferred authoring scope and stay outside draft reads until an approved reconciliation exists.

The typed draft records title, description, impact, remediation, DRAFT status, revision and original sourceLogIds. The initial source UUID must resolve in the trusted scope. Create inserts the draft and its V2 association atomically. Repeating a valid create request UUID for the same actor and scope returns CONFLICT, including concurrent submits. The fixture does not assign the same request UUID to different user actions. Missing source returns NOT_FOUND and leaves both tables unchanged.

Positive fixture: import the existing two-log synthetic PLogIt file, persist a draft with one original UUID, re-read it and compare the immutable import snapshot. Negative fixtures: repeated request, missing scoped source and invalid fields. Exact organization, client, engagement and issuer binding, replay retention and access policy need owner approval before activation.

## Authoring permissions and concurrent edits

Create, read, list and edit are Java service operations on a server-resolved organization/client/engagement/issuer scope. The service checks current TenantGuard membership under REVIEW_FINDING before looking up IDs. Existing provisional grants allow auditors and lead auditors, with discovery and writes restricted to the authoring scope. Read/list return only that scope’s original UUIDs. Finding text is auditor-owned. Edits accept text and a positive expected revision, change only the text and revision, and use a database compare-and-set. The check and write happen in the same statement. The create response reports revision 1. List uses a bounded UUID cursor.

Safe result kinds are UNAUTHENTICATED (401), FORBIDDEN (403), BAD_REQUEST (400), NOT_FOUND (404) and CONFLICT (409). A valid member with a wrong-scope ID gets NOT_FOUND; a denied member gets FORBIDDEN before lookup. There is no external endpoint, If-Match parser or client integration in this provisional slice. DRAFT is the only lifecycle state here. Approved role/tenant/issuer, input privacy and retention, authenticated HTTP/CSRF and review lifecycle remain separate requirements.
