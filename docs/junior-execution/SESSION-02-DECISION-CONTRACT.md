# Session 02 decisions and priority register prerequisites (JR-016–JR-020)

**Current truth:** PLogIt capture is not the JudgeIt finding model. Mirrored `JudgeIt - Planning Questions.md` contains open questions rather than owner-signed choices. `Suite - To Be Scoped.md` leaves cardinality, namespaces, CVSS policy, SLAs, report rules and privacy open. The 2026-11-06 Session01 directional approval in DEC-2026-01/02/03 covers conservative synthetic roles, local database and source namespace, **not** these detailed schema or privacy rules.

| Decision key | Recommended default for testing only | Owner / approval gate | Status and next evidence |
|---|---|---|---|
| `findingLogCardinality` | Many source log UUIDs per finding; finding has separate UUID | Product owner | PROPOSED; sign cardinality and dedup semantics |
| `customerNamespace` | Organization + client + engagement and local issuer namespace from authenticated context | Product/security owner | BLOCKED for real persistent schema; approve tenant scope |
| `cvssPolicy` | CVSS 4.0 vector/version/score fields; accept legacy 3.1 without recasting, severity separate from priority | Security/product owner | PROPOSED; approve metric and scoring standard |
| `slaCalendar` | Policy-versioned UTC due timestamp; no implicit business-day exclusions | Product owner | PROPOSED; approve holidays/timezone/pause/risk acceptance |
| `reportPolicy` | Lead review and explicit approval before report or PatchIt export | Product owner | PROPOSED; confirm sections/redaction and external sharing |
| `evidencePrivacy` | Deny real customer import until classification, sharing, retention and deletion rules signed | Privacy/security owner | BLOCKED for live processing; DEC-2026-04 |

All values remain **unapproved proposals**, not accepted domain requirements. A versioned file-only decision gate will keep migrations fail-closed until all required choices receive verified approval references. Synthetic fixtures must never be mistaken for owner consent. See `contracts/decision-register-v1.schema.json` when JR-017 adds it.

**Source inventory:** `planning/RES-application-plan/JudgeIt Workspace/Project Info/JudgeIt - Planning Questions.md`, `JudgeIt - Product Spec.md`, `planning/RES-application-plan/Suite - To Be Scoped.md`, `DECISIONS.md`, `SESSION-01-CONTRACTS.md`. No actual finding table, Flyway migration, SLA engine, report assembler, customer evidence store or deployed API currently exists. Authority remains with product/security/privacy owner, not this fixture file.
