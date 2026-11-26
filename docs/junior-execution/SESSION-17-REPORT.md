# JudgeIt Session 17 report preview evidence

Scope JR-161–JR-170. Phase 09 stacks on unmerged Phase 08.

## JR-161

Inventoried report ownership and open requirements. Product Spec §4.4 leaves branded format and sections open. At Phase 08 `bb18b27792024c3c344b7539fe60e21eec1acf93`, the implementation inventory contains a scoped finding repository and lifecycle, CVSS assessment, references, and immutable source links. No report package, route, approval record or client export exists. Compared the Phase 08 head to main and confirmed draft PR #8 and its preceding successful PR regression 45741171966. The product owner owns scope/branding and section approval. The privacy and security owners own disclosure, entitlement and release requirements. Phase 08 sign-off is pending. This inventory required no migration or API call.

## JR-162

Specified the provisional report outline and typed snapshot boundary. Use JudgeIt branding and fixed sections for methodology, executive summary, scope, limitations and findings. A JudgeIt report author supplies bounded section copy and explicit redacted finding copy. The snapshot adapter supplies finalized, scoped findings, CVSS severity, structured reference IDs and immutable internal source keys from one consistent revision. Require the existing scoped lead permission, reject mixed scope and stale approved copy, and omit ineligible findings. The acceptance fixtures exercise a finalized finding plus draft, withdrawn, foreign-scope and stale cases. The owner still needs to approve branding, sections, allowed disclosure and external access.

## JR-163

Implemented the scoped report template and extended the existing regression workflow to Phase 09. `ReportTemplate.java` owns outline validation, finalized finding selection, linkage checks and internal provenance. It makes no writes and introduces no migration. Maven on JDK 21.0.9 compiled the main and test sources successfully. The first focused test run then failed while resolving Surefire artifacts. The component is unregistered and can be dropped without data rollback. Report policy and trusted snapshot wiring remain pending.
