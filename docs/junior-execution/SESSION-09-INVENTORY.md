# Session 09 prerequisite inventory

## JR-081 source and read ownership

Baseline `70e5873d4a62dddf9cb476b760fbfea650cdfc5f`, phase 05 stacked on draft Phase 04 PR #4. Inspected the recursive Git tree, JudgeIt product spec and Phase 05 roadmap, `ImportRepository`, `LegacyPLogItParser`, `TenantGuard`, `AccessPolicy`, `BootstrapSecurity`, the isolated V2–V4 migrations and Phase 04 CI. No SourceEvidence or EvidenceController was present. V2 locks source rows against update/delete/truncate, V3 tracks original scoped UUID, record digest and first file digest, V4 marks import attempts. `READ_SOURCE_EVIDENCE` requires organization, client, engagement and auditor permissions. Keep the controller unregistered and use the existing SQL schema. Owner approval is open for issuer binding, private authenticated transport, evidence visibility, privacy and retention under DEC-2026-04/06. Actual producer artifacts and re-export behavior remain INT-001. Reviewer: Builder Lead.
