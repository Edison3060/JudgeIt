# Session 09 immutable evidence contract

## JR-082 read-only source model

`judgeit.source-evidence.s09.v0` is a JudgeIt-local typed snapshot over the synthetic Phase 04 journal. Use an original source log UUID with a server-resolved organization, client, engagement and issuer namespace. Check READ_SOURCE_EVIDENCE through TenantGuard before querying, then use the entire composite key. An authorized scope miss returns the standard NOT_FOUND error. The isolated adapter has one read operation without HTTP registration.

Return original title, nullable target, description and result Markdown, optional code block and language, original createdAt text and reviewState, and immutable attachment filename metadata. Provenance comes from the first persisted import: issuer namespace, PLogIt engagement number as a decimal string, batch UUID, and local SHA-256 digests of import file and log. JSONB can change envelope formatting. Scalar strings, nulls and array order retain their values. The digests describe import-time representations and do not authenticate PLogIt. No auditor judgment is written to source evidence.

Synthetic acceptance uses fixtures/plogit-multilog.json. Both IDs and scoped results must match the import fixture, including nulls and attachment names. Wrong issuer and nonexistent UUID should return the same scoped miss. Denied permissions must stop the read. Source update, delete and truncate stay rejected by V2. Scope, privacy, issuer binding and real exports still require owner acceptance under DEC-2026-04/06 and INT-001.

Rollback of the prototype removes the unattached adapter and reader. V2–V4 stay in disposable test schemas only.

## JR-087 inert display

EvidenceDetail accepts the typed, already-authorized snapshot. React renders title, target, source ID, original timestamp and review state as text. Description and result keep their Markdown source and whitespace. Code displays in a code element. Links and HTML embedded in source fields are visible as text. Attachment names appear under “Attachment metadata only” and create neither hyperlinks nor images. The component creates no active URL attributes, HTML interpolation, code execution, requests, or route. No backend transformation of canonical data is needed. Render-only rollback removes the isolated component.

Tests use synthetic text, Markdown link notation, a fenced sample and optional standalone code. A second case supplies HTML-like text, an event attribute and a nonnavigable synthetic JavaScript-scheme marker. Expected DOM has text nodes and static elements only. No evidence is modified. This follows OWASP text-sink guidance, accessed 2026-11-23. See [Cross Site Scripting Prevention Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Cross_Site_Scripting_Prevention_Cheat_Sheet.html).

Signed authorization, visibility, retention and genuine authenticated browser acceptance remain open.
