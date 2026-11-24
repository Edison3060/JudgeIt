# Session 13 CVSS prerequisites

Phase 07 is stacked on unmerged Phase 06 at `e1ba3aeb54ee892daed891fb36b8b2488006c974` (draft PR #6). Scope is JR-121 through JR-130.

- The Phase 06 tree has Java 21, Spring Boot, a draft finding model, exact organization/client/engagement/issuer checks, and disposable PostgreSQL migrations V2–V8. V7 records review transitions and V8 records grouping. No CVSS assessment, validator, calculator, editor or approved CVSS production migration appears in the inspected source paths. Existing findings have no inferred score.
- Use the JudgeIt product specification and suite handoff contracts for ownership, and FIRST CVSS v4.0 for vector semantics. The PLogIt source snapshot and its original IDs are evidence. An assessment is JudgeIt-authored metadata for one finding.
- The owner still needs to approve persistence and retention policy, edits and reviewer policy, legacy v3.1 acceptance and release dependencies. Phase 06 is still pending sign-off. Preserve its pending gates and exercise any independent slice in a disposable test database.
- Technical severity, business priority and SLA policy have separate meanings. No PatchIt contract change is required in this session.

## Vector and assessment contract (JR-122)

A v4.0 vector is an exact, case-sensitive string of at most 256 characters. Use FIRST Table 23 order, all eleven Base metrics, and at most one of each optional metric. Preserve supplied optional values, including explicit X and Supplemental metrics. Threat/Environmental nomenclature includes T or E only when a corresponding metric has a defined value. Supplemental values affect neither score nor nomenclature. A validated vector exposes the four metric groups and its Base-only projection.

An assessment records the standard, exact vector, Base score, full-vector score, nomenclature, engine identifier/version, scoring actor, recording time and finding revision. Scores are finite, in 0.0–10.0, at one-decimal precision. A verification fixture can exercise invalid engine output, while the write boundary accepts only a vector and never trusts a caller's score. New assessments accept v4.0 only. Existing legacy values have no migration or coercion path here. Recognition/storage policy for v3.1 imports remains an owner decision. This contract is provisional.

Positive fixture: `CVSS:4.0/AV:N/AC:L/AT:N/PR:N/UI:N/VC:H/VI:H/VA:H/SC:H/SI:H/SA:H/E:A/CR:H/IR:H/AR:H/MAV:L/MAT:P` yields 10.0 Base and 8.9 CVSS-BTE (FIRST Examples). Invalid fixtures include a 3.1 prefix with 4.0 metrics, a repeated Base metric, reordered metrics, an unknown value, duplicate and trailing delimiters, and NaN or infinity in a score.
