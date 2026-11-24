# Session 13 CVSS prerequisites

Phase 07 is stacked on unmerged Phase 06 at `e1ba3aeb54ee892daed891fb36b8b2488006c974` (draft PR #6). Scope is JR-121 through JR-130.

- The Phase 06 tree has Java 21, Spring Boot, a draft finding model, exact organization/client/engagement/issuer checks, and disposable PostgreSQL migrations V2–V8. V7 records review transitions and V8 records grouping. No CVSS assessment, validator, calculator, editor or approved CVSS production migration appears in the inspected source paths. Existing findings have no inferred score.
- Use the JudgeIt product specification and suite handoff contracts for ownership, and FIRST CVSS v4.0 for vector semantics. The PLogIt source snapshot and its original IDs are evidence. An assessment is JudgeIt-authored metadata for one finding.
- The owner still needs to approve persistence and retention policy, edits and reviewer policy, legacy v3.1 acceptance and release dependencies. Phase 06 is still pending sign-off. Preserve its pending gates and exercise any independent slice in a disposable test database.
- Technical severity, business priority and SLA policy have separate meanings. No PatchIt contract change is required in this session.
