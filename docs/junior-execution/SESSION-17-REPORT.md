# JudgeIt Session 17 report preview evidence

Scope JR-161–JR-170. Phase 09 stacks on unmerged Phase 08.

## JR-161

Inventoried report ownership and open requirements. Product Spec §4.4 leaves branded format and sections open. At Phase 08 `bb18b27792024c3c344b7539fe60e21eec1acf93`, the implementation inventory contains a scoped finding repository and lifecycle, CVSS assessment, references, and immutable source links. No report package, route, approval record or client export exists. Compared the Phase 08 head to main and confirmed draft PR #8 and its preceding successful PR regression 45741171966. The product owner owns scope/branding and section approval. The privacy and security owners own disclosure, entitlement and release requirements. Phase 08 sign-off is pending. This inventory required no migration or API call.

## JR-162

Specified the provisional report outline and typed snapshot boundary. Use JudgeIt branding and fixed sections for methodology, executive summary, scope, limitations and findings. A JudgeIt report author supplies bounded section copy and explicit redacted finding copy. The snapshot adapter supplies finalized, scoped findings, CVSS severity, structured reference IDs and immutable internal source keys from one consistent revision. Require the existing scoped lead permission, reject mixed scope and stale approved copy, and omit ineligible findings. The acceptance fixtures exercise a finalized finding plus draft, withdrawn, foreign-scope and stale cases. The owner still needs to approve branding, sections, allowed disclosure and external access.

## JR-163

Implemented the scoped report template and extended the existing regression workflow to Phase 09. `ReportTemplate.java` owns outline validation, finalized finding selection, linkage checks and internal provenance. It makes no writes and introduces no migration. Maven on JDK 21.0.9 compiled the main and test sources successfully. The first focused test run then failed while resolving Surefire artifacts. The component is unregistered and can be dropped without data rollback. Report policy and trusted snapshot wiring remain pending.

## JR-164

Verified the synthetic Lead Auditor preview assembly. `mvn -Dtest=ReportPreviewTest test` passed 1 test with no failures or skips on JDK 21.0.9 and Maven 3.9.11 after regenerating the runtime proxy settings. The assembled outline matched the fixture, the one finalized row included the explicit publication copy and HIGH severity, and its immutable internal provenance retained the exact source key. The source content and source identity were unchanged. The fixture exercises an in-memory projection; authenticated persistence and client delivery remain pending.

## JR-165

Verified report eligibility and isolation. `mvn -Dtest=ReportPreviewTest test` passed 4 tests with no failures or skips. Draft, in-review, withdrawn, and unselected finalized rows were omitted. Wrong tenant scopes, client-viewer membership and absent sessions were denied before processing rows. Foreign engagement candidates, stale copy and missing or mismatched source keys were rejected with `INVALID_REPORT_SNAPSHOT`. The existing source UUID was unchanged. Approval and HTTP cases remain pending.

## JR-166

Inventoried safe rendering prerequisites. Phase 08 has inert evidence display in `frontend/src/pages/EvidenceDetail.tsx`, a Chrome regression for text, attachments and the SLA panel, typed canonical finding references, and a prefix-scoped source repository. No report renderer or producer-provided attachment bytes are available in the baseline. Product and privacy owners govern disclosure and redaction, and security owns renderer and delivery review. Local Chrome 149, running `sh scripts/test-session-09-browser.sh`, passed prior evidence and SLA fixtures. There is no report migration to inventory.

## JR-167

Specified a bounded UTF-8 HTML preview as the provisional renderer. Treat author copy as plain text, render a fixed table with up to 50 rows and 10 reference identifiers per row, and keep images and attachment bytes outside the preview. Use only explicit redacted copy selected for the precise finding revision. Preserve the exact source keys in the internal model and omit them from HTML alongside URLs, raw evidence and private notes. The positive fixture checks the expected title, severity and references. Negative fixtures cover markup-like and oversized text, unsupported characters, excess rows, and absent attachment bytes. Branding/disclosure approval and PDF delivery remain separate gates.

## JR-168

Implemented `ReportRenderService.java` with fixed HTML, text escaping, identifier-only references and a restrictive document policy. The renderer accepts only a snapshot assembled under the existing scoped Lead Auditor permission. Source keys remain internal and the renderer has no attachment, file or network access. Strengthened source-key equality so duplicate or over-limit source lists are rejected before copying. Maven compiled both classes and the 4 assembly tests passed. There is no route, persistent artifact, schema migration or rollback operation.

## JR-169

Verified rendering of a synthetic finalized finding. `mvn -Dtest=ReportPreviewTest test` passed 5 tests with no failures or skips. Parsed the generated HTML and checked the JudgeIt heading, five report sections, selected finding title, HIGH severity and CWE-79. The output omitted the source note, original source UUID and external URL. The tested client format is an HTML preview. PDF, report persistence and HTTP download await the approval and export work.

## JR-170

Verified bounded, inert rendering with missing attachments. `mvn -Dtest=ReportPreviewTest test` passed 7 tests with no failures or skips. HTML and Markdown-like fixture strings remained literal text. Parsed output contained only the intended table, with no image, link or added markup nodes. Excess rows and references, oversized content, unsupported controls and unpaired Unicode surrogates returned `INVALID_REPORT_SNAPSHOT`. A subsequent valid preview still passed. Browser and release delivery policy remain open.
