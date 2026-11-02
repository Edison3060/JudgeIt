# JudgeIt — Offline Builder Lead reading guide

This local repository's root **is** the application implementation folder. The source RES blueprint was under `JudgeIt Workspace/JudgeIt/`; translate those implementation path prefixes to this repository root. Do not create a nested second app tree under `planning/`.

**Plan source:** `Edison3060/RES-application-plan` at `596f8a1ad0997f2cdacfcc859107f3b642e2e545`, mirrored into `planning/RES-application-plan/`. All source specification and roadmap files are preserved unchanged. `planning/RES-application-plan/JudgeIt Workspace/JudgeIt/README.md` is a historical scaffold README; root README gives the verified current status.

**Read order:** `RES-application-plan/Suite - Research Refresh 2026-11-02.md`, `Suite - Master Spec.md`, `Suite - Handoff Contracts and Evidence.md`, `Suite - To Be Scoped.md`, then `JudgeIt Workspace/Rules to Follow/`, `JudgeIt Workspace/Project Info/` and all `08-junior-execution-roadmap` files. Read current implementation paths and check real existence before task work. Do not assume old references to `.env.example`, CI, backend or frontend mean those files exist.

**Process:** The GLM 5.3 Builder Lead controls task assignments, review, local Git checkpoint commits, evidence tracking and backups. Only DeepSeek V4.1 1017 subagents implement/change code or tests. Use one fixed model per role throughout JR-001–JR-240. Each task may create a local checkpoint even if blocked; DONE requires actual executed tests and review. Run no Git push/pull/fetch, deploy, or network operations during the offline development session. Preserve your separate repository's source and documentation provenance.

**Source mirroring caveat:** Original suite-wide README links to other application workspaces which are deliberately not copied into this app-only repository; consult the canonical RES planning repository for those. The application-specific roadmap and its links to suite root files remain at their original relative locations in this mirror.
