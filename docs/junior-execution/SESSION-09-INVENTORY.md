# Session 09 prerequisite inventory

## JR-081 source and read ownership

Baseline `70e5873d4a62dddf9cb476b760fbfea650cdfc5f`, phase 05 stacked on draft Phase 04 PR #4. Inspected the recursive Git tree, JudgeIt product spec and Phase 05 roadmap, `ImportRepository`, `LegacyPLogItParser`, `TenantGuard`, `AccessPolicy`, `BootstrapSecurity`, the isolated V2–V4 migrations and Phase 04 CI. No SourceEvidence or EvidenceController was present. V2 locks source rows against update/delete/truncate, V3 tracks original scoped UUID, record digest and first file digest, V4 marks import attempts. `READ_SOURCE_EVIDENCE` requires organization, client, engagement and auditor permissions. Keep the controller unregistered and use the existing SQL schema. Owner approval is open for issuer binding, private authenticated transport, evidence visibility, privacy and retention under DEC-2026-04/06. Actual producer artifacts and re-export behavior remain INT-001. Reviewer: Builder Lead.

## JR-086 display ownership

At `8fc560629ff3d36b971493e010fe15c6b717a61c`, App.tsx routes /evidence to the empty queue and has no evidence detail route. Neither EvidenceDetail nor EvidenceRenderService exists on the branch. Imports.tsx has receipt metadata and a missing-bytes caveat but no renderer. The parser accepts original Markdown, optional code and attachment filenames. Product spec requires safe handling of untrusted Markdown and attachment metadata. The app uses React 18 and has jsdom tests. Frontend owns text rendering. Owner DEC-2026-04/06 must approve authenticated viewing, evidence classification and retention. Real attachment bytes and retrieval grants are absent from INT-001. Reviewer: Builder Lead.
