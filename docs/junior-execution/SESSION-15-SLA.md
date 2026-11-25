# Session 15 SLA policy and deadline evidence

## JR-141 policy inventory

Phase 08 stacks on reviewed Phase 07 head `68cd58b4c6f343ad4cf2690d5ff0ce492a672f84`. Phase 07 [draft PR #7](https://github.com/Edison3060/JudgeIt/pull/7) remains open and its [last executable PR regression](https://github.com/Edison3060/JudgeIt/actions/runs/45532177569) passed. Phase 07 sign-off remains open.

The [app product specification](../../planning/RES-application-plan/JudgeIt%20Workspace/Project%20Info/JudgeIt%20-%20Product%20Spec.md) presents example deadlines and leaves their rules for scoping. The suite handoff spec proposes a policy version and due timestamp. `fixtures/decisions-proposed.json` marks `slaCalendar` PROPOSED. No approval reference exists in the decision record read for this slice. `Finding.java` carries identity, status, revision and source UUIDs. `PriorityService` and disposable V11 preserve explicit business priority separately from CVSS. Neither owns a clock or an SLA policy. The requested production `SlaPolicy.java` lookup returned 404. `rg -n 'SLA|deadline' backend/src frontend/src` across the fetched Phase 07 source returned exit 1 with no matches. No existing SLA migration was found in the branch comparison.

The product owner owns event choice, priority mapping, time basis, timezone, holidays and exceptions. The security/privacy owners own live tenant scope, access and retention. Builder Lead reviewed the source inventory. Schema approval and the original Phase 07 acceptance gate are pending.
