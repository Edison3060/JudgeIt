# Session 11 finding authoring contract (provisional)

The server generates a finding UUID independently of source UUIDs and request keys. FindingIdentity retains the organization/client boundary from V2. A draft additionally records its authoring engagement and issuer for exact-scope access. Existing V2 fixture findings retain their identity and links. They have no inferred authoring scope and stay outside draft reads until an approved reconciliation exists.

The typed draft records title, description, impact, remediation, DRAFT status, revision and original sourceLogIds. The initial source UUID must resolve in the trusted scope. Create inserts the draft and its V2 association atomically. Repeating a request UUID for the same actor and scope returns CONFLICT, including concurrent submits. The fixture does not assign the same request UUID to different user actions. Missing source returns NOT_FOUND and leaves both tables unchanged.

Positive fixture: import the existing two-log synthetic PLogIt file, persist a draft with one original UUID, re-read it and compare the immutable import snapshot. Negative fixtures: repeated request, missing scoped source and invalid fields. Exact organization, client, engagement and issuer binding, replay retention and access policy need owner approval before activation.
