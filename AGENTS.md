# JudgeIt Builder Lead: repository-first operating rules

**Model-agnostic:** The user chooses the Session Lead model outside the repository and optionally supplies SUBAGENT_MODEL for subagents. These instructions do not require a specific provider, model family, or coding platform.

This is the independent `Edison3060/JudgeIt` repository. The root is the future/current codebase; `planning/RES-application-plan/` contains source specifications, not a nested app implementation.

Every new development session: read `docs/junior-execution/BUILDER-LEAD-PROMPT.md`, `SESSION-PROTOCOL.md`, `SESSION-INDEX.md`, `STEP-REGISTER.md`, `STEP-LOG.md`, `SESSION-HANDOFF.md`, `DECISIONS.md`, the selected original phase and current source. Follow mirrored `JudgeIt Workspace/Rules to Follow/Master Prompt.md` and app rules.

The owner selects `SESSION_NUMBER`, `USE_SUBAGENTS`, and `SUBAGENT_MODEL` per fresh chat. Read real repository status, not old chat memory. Use subagents if requested and actually supported; otherwise Lead does work. Run actual tests. For every JR, update register + append log + update handoff + Git commit + push to phase branch. Stop after the selected 10 JRs; do not run a future session automatically. At the end present the owner sign-off checklist. Phase PR merges are authorized only after actual checks pass.

Make routine engineering decisions; before any owner-reserved decision, present your **recommended option**, why, alternatives/trade-offs and affected JR IDs. Do not guess tenant, contract, privacy or security rules. Never invent tests or deployment claims. Never deploy to production without explicit new permission.
