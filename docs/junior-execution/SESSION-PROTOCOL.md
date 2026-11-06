# JudgeIt: development session constitution and execution procedure

## Owner-approved autonomy, provisional cross-app progress, and readiness (current session policy)

These rules supersede older instructions below when they would otherwise force routine owner questions or BLOCKED status solely because a sibling app is unfinished. The owner has already approved **proceeding with the Lead's recommendation** within the selected ten-JR increment. State a concise Intake plan, choose an evidence-based reasonable implementation, document the recommendation/rationale in DECISIONS and STEP-LOG, and implement through the last assigned JR without seeking routine sign-off. **The user sign-off is at the numbered session boundary**, not after every small recommendation or task.

If an upstream/downstream application or JSON contract is unfinished, **make the best documented provisional assumption and implement a swappable versioned file adapter, validator, and synthetic contract fixtures**. Prefer actual sibling repository code/approved specifications if available. Record every assumption and its verification debt in `INTEGRATION-ASSUMPTIONS.md` plus the current JR STEP-LOG. Keep one-way offline JSON and app-owned databases. Never claim a synthetic fixture proves a real producer integration. Where real cross-app evidence is mandatory, keep that criterion IN REVIEW rather than marking it DONE or blocking independent development. Never silently change a frozen API, tenant/privacy baseline, authorization rules or security requirements.

For every JR, update its STEP-REGISTER row, append a dated STEP-LOG entry, update SESSION-HANDOFF, record relevant assumptions, make a JR-labeled Git checkpoint and push it. During an interrupted run, resume the same SESSION_NUMBER from the persisted branch. If the original 20-step phase acceptance/CI gate is not met, do not merge its PR; safe later work may continue on a documented branch based on that unmerged phase branch with clear stacked ancestry.

At the end of the selected ten-JR session, **explicitly tell the owner if the next session may start**: READY, READY WITH PROVISIONAL INTEGRATION (local work can continue, named integration proof still pending), or NOT READY (a specific unsafe or blocking local prerequisite). Give the exact next SESSION_NUMBER/JR, concrete tests, SHAs/PRs and open verification debt. Stop until the owner initiates the next session.

Only seek separate owner approval for genuinely unsafe/irreversible operations that cannot be isolated, including production deployment or destructive live data changes, disclosure of sensitive data, or weakening required security protections. When this exception applies, give the recommended safe choice first, alternatives and affected JRs; proceed on independent work.

## One fresh chat = one authorized 10-step session

- Read `AGENTS.md`, `planning/README.md`, `SESSION-INDEX.md`, `STEP-REGISTER.md`, `STEP-LOG.md`, `DECISIONS.md`, `SESSION-HANDOFF.md`, relevant suite/app specs, the source phase file, and the original [Master Prompt](../../planning/RES-application-plan/JudgeIt%20Workspace/Rules%20to%20Follow/Master%20Prompt.md).
- The owner chooses SESSION_NUMBER 01–24; the corresponding exact JR range is defined in SESSION-INDEX. The old 12 phases of 20 tasks remain authoritative. Never work on the next 10-JR batch without a new explicit SESSION_NUMBER.
- Begin in **Intake**: verify real repo/branch/status, classify the work, summarize a concise plan, dependencies, verification approach and the expected single 10-step checkpoint. The user's selection of the session number authorizes routine implementation inside that scope. Keep the original Master Prompt's Strategy, Build, Refine and Handoff awareness.
- At session end, present the original Master Prompt's sign-off checklist, **stop**, and wait for the owner to start the next session. Do not stop after each of the 10 individual steps merely to request routine approval.
- If interrupted, rerun the **same** session number and resume unfinished work using committed and pushed evidence. A fresh coding session has no prior context.

## Subagent configuration

The user selects the Session Lead model outside this prompt. Do not prescribe a Lead model or platform. The optional subagent model comes only from the user's SUBAGENT_MODEL value.

- `USE_SUBAGENTS: YES`: delegate implementation and tests to real available subagents. Use `SUBAGENT_MODEL` if the environment actually supports selecting it. If unavailable, report the fallback and perform the work directly as Lead; never pretend delegation or model selection occurred.
- `USE_SUBAGENTS: NO`: perform implementation and testing directly. The model-name placeholder is ignored.
- In either mode the Lead owns architecture, code review, integration, tests, GitHub history, and tracker accuracy. Parallel subagents must have exclusive file ownership.

## Product boundary

**JudgeIt** is responsible for auditor evidence, findings, CVSS and downstream remediation-task JSON. Its upstream interface is PLogIt's actual unversioned approved-log JSON, not an imagined complete evidence bundle. **Guardrails:** Preserve imported log UUIDs and evidence provenance; imported evidence remains immutable; auditor findings are separate; maintain tenant/role/CSRF enforcement and an approved CVSS/SLA policy; own remediation-tasks.json for PatchIt.

- Use a separate app database and approved one-way offline JSON handoffs. Do not edit another application repository from this session.
- The original root scaffolding is not proof of a built backend, frontend, CI, database or deployment. Inspect source and tests. Do not implement frozen/undefined product choices on a guess.

## Per-10-step GitHub lifecycle

- This workflow authorizes commits, pushes, PRs and merge of accepted work inside `Edison3060/JudgeIt`; production deployment is **not** authorized. Never bypass branch protections or security checks.
- Original phase XX uses `work/judgeit-phase-XX`. For Session A (odd), create the branch from up-to-date main unless it already exists and must be resumed. For Session B (even), continue the **same** phase branch and the previous session's history; don't abandon unfinished prerequisite steps.
- **After each JR:** mark IN PROGRESS when starting; review requirements and actual files; implement/verify; run available real positive, negative and security tests; capture exact observed result and failed/unavailable checks; update the register row; append full evidence to STEP-LOG; update SESSION-HANDOFF; make a reviewed JR-labeled Git commit and push the branch. Commit a docs-only checkpoint for BLOCKED or no-code verification. Do not call it DONE without evidence.
- For even sessions, after all original 20 phase tasks meet their exit criteria, run the phase regression gate, inspect required CI, open/update PR and merge it into main if accepted. If unresolved mandatory checks or owner approval block gate, leave branch/PR unmerged and report the exact blocker. Do not force a failing merge.
- Preserve existing Git history and secrets; do not commit credentials, customer data, generated dependencies or useless build artifacts. Production changes require separate owner approval.

## Master Prompt: standing principles with bounded-session cadence

- Scope before work; recommend the highest-value approach, identify risks, compare alternatives when material and verify assertions from primary repo docs, real source, commands and tests.
- Distinguish verified fact, inference and unbuilt work; no overclaiming, false DONE, fake tests or claims of deploy. Use concise plain prose; observe the Master Prompt's no-marketing-buzzwords and no-em-dash writing preferences where applicable.
- This repo holds the **constitution** (AGENTS + this protocol), **specification** (mirrored suite/app files), **log** (STEP-LOG and DECISIONS) and **self-contained handoff**. Update them during execution, not afterward.
- Owner questions: decide routine engineering details independently. For genuinely protected product, roles/tenant, JSON schema, privacy/data-retention, irreversible migrations or deployment decisions, write an entry in DECISIONS and ask **recommended option first → why → alternatives → affected JR IDs → direct approval request**. Block only dependent JRs and continue safe independent work.
- Follow all `JudgeIt Workspace/Rules to Follow/` constraints, including security checks and source-code conventions. Do not insert Java/TypeScript/CSS code comments if prohibited in those rules.

## End-of-session checklist

Report exact selected session, JR-by-JR DONE/IN REVIEW/BLOCKED statuses, links/SHAs, tests actually run, remaining product questions, phase gate status and next safe JR. Then show:
- [ ] Changes and chosen approach are understandable.
- [ ] Inputs validated, errors handled and protections server-enforced.
- [ ] No secrets, security shortcuts, unsupported claims or unverified compliance.
- [ ] Source/command/fixture/expected-and-actual evidence recorded.
- [ ] Every selected JR register row reviewed; every attempted JR has a log entry and handoff update pushed.
- [ ] Owner approves proceeding to a *new* numbered session.

Stop. A work session is not authorization to automatically run the next numbered batch.
