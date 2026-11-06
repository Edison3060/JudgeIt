# JudgeIt: append-only per-JR evidence and execution log

Update this file **after every attempted JR**, whether DONE, BLOCKED, IN REVIEW, VERIFIED NO CHANGE, or interrupted. A summary covering ten tasks is insufficient. Never delete historical failures or silently rewrite entries; append correction entries with timestamps.

## Entry template

### YYYY-MM-DDTHH:MM:SSZ | Session NN | JR-XXX | STATUS
- **What / changed files:** Actual implementation, inspection, tests, or no-code result.
- **Why / approach:** Justification and alternatives rejected.
- **Previous state → new state:** Include verified-no-change result where appropriate.
- **Exact acceptance:** Success, failure, authorization, contract and rollback cases from source phase.
- **Executed evidence:** Test command, fixture/source commit, expected vs actual, exit code; explicit unavailable or failed checks.
- **Security and contract checks:** Tenant/CSRF/privacy/schema/producer validation as applicable.
- **Decision / approval:** Approved decision ID, none required, or pending recommendation in DECISIONS.
- **Roadblock / resolution:** Evidence and the unresolved dependency.
- **GitHub checkpoint:** Branch, commit SHA / PR (if current commit SHA not yet known, append follow-up reference).
- **Learning and next safe JR:** Precise next action.

## Actual JR entries

_None yet. These planning files do not prove application JR work or test acceptance._
