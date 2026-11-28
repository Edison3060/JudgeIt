# JudgeIt Session 21 handoff

Phase 11 stacks on unmerged [Phase 10 PR #10](https://github.com/Edison3060/JudgeIt/pull/10) at `763125d27cb3b6f17f2bede8ae5ae258dfa27727`. The live controller governs resumption.

- JR-201 DONE. Inventory the existing import boundary.
- JR-202 IN REVIEW. Specify the bounded legacy import contract.
- JR-203 IN REVIEW. Enforce the parser cap while reading uploads.
- JR-204 IN REVIEW. Verify exact-cap ingestion and replay provenance.
- JR-205 IN REVIEW. Verify a rejected upload stops reading before journal writes.
- JR-206 DONE. Inventory current authorization and HTTP ownership.
- JR-207 IN REVIEW. Specify the scoped authorization and CSRF regression matrix.
- JR-208 IN REVIEW. Add the persisted-scope role and action matrix.
- JR-209 IN REVIEW. Exercise every supported mutation verb over loopback HTTP.
- JR-210 IN REVIEW. Verify cross-scope and rejected mutation outcomes.

[Session 21 evidence](SESSION-21-SECURITY.md) records commands, boundaries and outstanding approvals. Production remains behind the health-only security bootstrap. Protected routes, approved issuer and tenant authority, configured read deadlines, real deployment rate limits, security/privacy acceptance and authentic PLogIt/PatchIt contracts remain open.
