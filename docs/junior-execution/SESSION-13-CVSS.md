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

## Calculator prerequisites and integration contract (JR-126–127)

Phase 06 provides the guarded findings service and review transitions. It has no scoring engine, editor or authenticated finding route. The pinned in-process Java library is `us.springett:cvss-calculator:1.5.1` (Apache-2.0). Confirmed the released API and parser source and compared its output with the FIRST reference at `c5b0d409ae9f57c44264c6ce5f27d89298e1d32a` using 2,000 seeded Base/Threat/Environmental vectors. Every score matched to one decimal. The library parser is not the validation boundary. FIRST owns CVSS, used by permission.

The provisional service accepts a trusted scope, authenticated token, finding UUID, expected revision and vector. It uses the existing finding permission. For exact-scope DRAFT only, a single SQL statement increments the finding revision and appends one V9 assessment with the returned revision and server-supplied actor/time. Current lookup returns empty for a scoped existing unscored finding and the latest assessment for a scored one. Missing scope returns the existing safe authorization or not-found response. Stale revisions and non-draft writes return CONFLICT. Malformed vectors return BAD_REQUEST independently of their contents. Calculator/storage failures return INTERNAL_ERROR without details.

V9 is under test resources only. To roll back the prototype, discard the disposable database/schema and revert the scoring slice together. No shared or live data participates. Do not change evidentiary UUIDs, imported snapshots, text or source links. Browser editing, HTTP/CSRF, approval and legacy imports remain pending. Business priority, SLA and PatchIt serialization are outside this assignment.

Sources checked 2026-11-24: [FIRST specification](https://www.first.org/cvss/v4.0/specification-document), [FIRST reference source](https://github.com/FIRSTdotorg/cvss-v4-calculator/tree/c5b0d409ae9f57c44264c6ce5f27d89298e1d32a), [FIRST examples](https://www.first.org/cvss/v4.0/examples), [Java library 1.5.1](https://central.sonatype.com/artifact/us.springett/cvss-calculator/1.5.1).
