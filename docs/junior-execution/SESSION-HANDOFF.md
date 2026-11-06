# JudgeIt: self-contained Session 01 handoff

**Session:** 01 / original phase 01A, JR-001–JR-010 only. **Branch:** `work/judgeit-phase-01`. **Base main:** `7801248ec33ed879b3e9e7010fe6bc2adaca773a`. **Latest checkpoint:** JR-010 external-app assumptions follow-up.

| Field | Verified state |
|---|---|
| DONE | JR-001, JR-002, JR-003, JR-006, JR-007, JR-008 (6/10) |
| IN REVIEW | JR-004, JR-005, JR-009, JR-010 (4/10, internal runtime integration acceptance pending) |
| BLOCKED due to external applications | **None**; owner authorized provisional assumptions and later integration merge |
| Code | AccessPolicy, OwnershipPolicy, OfflineAppHandoff, PolicyTest, OfflineAppHandoffTest and scripts/test-session-01.sh |
| Executed tests | `sh scripts/test-session-01.sh` JDK21: PASS 37 original + PASS 16 adapter assertions, exit 0. `javac -Xlint:all --release 21`: PASS with zero warnings. Source scan: no runtime HTTP/JDBC references. |
| Not yet tested | Spring/HTTP auth, CSRF, PostgreSQL persistence/tenant filtering, real PLogIt JSON parser, PatchIt consumer contract, Docker Compose runtime merge, frontend/browser, CI, rollback |
| Assumptions | `EXTERNAL-APP-ASSUMPTIONS.md`; source UUID preserved, issuer from JudgeIt context; no invented PLogIt fields; outbound PatchIt bytes opaque |
| Privacy | DEC-2026-04 retention/classification not yet defined; synthetic development continues, but real-data import or production use remains unauthorized |
| Branch PR/merge | No PR and no merge; odd 10-JR session is not the original 20-JR phase acceptance gate |
| Production | Not deployed and not authorized |
| Next eligible | Finish JR-004/005/009/010 JudgeIt runtime acceptance when backend exists; a separately authorized Session 02 is needed for JR-011–020 |
| Boundary | **STOP at JR-010**; no work beyond session range |

## Verified source and integration distinction

Read AGENTS.md, planning/README.md, original phase 01, mirrored suite and JudgeIt specs, Master Prompt, SESSION-PROTOCOL, SESSION-INDEX, STEP-REGISTER, STEP-LOG and DECISIONS on restart. The current plain-Java policy domain slice is not a running Spring Boot backend. The provisional adapter stages selected approved/exported PLogIt record bytes and producer-owned future PatchIt output in memory after authorization, but does not parse real JSON, write DB records, call foreign apps or establish interoperability. See `EXTERNAL-APP-ASSUMPTIONS.md` for merge-time evidence requirements.

## Owner directive and continuation

Owner explicitly instructed on 2026-11-06: assume other RES app details for independent local implementation and integrate the real apps later. External application readiness is not a development blocker. Do not mark unexecuted JudgeIt runtime tests as passed, guess future producer JSON fields, share DB credentials, deploy, or force a PR merge. Keep the 4 internal runtime steps IN REVIEW until verified. No JR-011 work without a new selected session.
