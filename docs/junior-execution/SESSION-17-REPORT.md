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

## Reconciled validation

[Push CI 45836272199](https://github.com/Edison3060/JudgeIt/actions/runs/45836272199) and [draft PR CI 45836287735](https://github.com/Edison3060/JudgeIt/actions/runs/45836287735) passed on executable `d6cdabf40244e637678017f396b9447660ce5ce4`. The PR merge candidate had the same Git tree.

Local `mvn verify` passed 95 JUnit tests (7 report tests), zero failures/errors/skips, on JDK 21.0.9, Maven 3.9.11 and isolated PostgreSQL 16.9. The verification runner used the existing disposable-schema test flags, a workspace temp directory and an explicit Mockito test agent. The first two full local attempts had harness failures: 45 fixture-gate assertions with the local CI marker unset and initially 8 Tomcat startup errors due to the default temp directory. The corrected run passed with no repository changes to those gates. `npm --prefix frontend test` passed 19 Vitest tests and `npm --prefix frontend run build` passed TypeScript and Vite. Earlier JDK policy checks passed 37 and 16 assertions. The Python suites passed 14 and 5 tests plus existing JSON schema and synthetic fixture checks. The existing Chrome evidence/SLA smoke passed. A synthetic scoped Java preview rendered via Chrome 149 headless `--dump-dom` showed the expected title, HIGH and CWE-79 with one table, no active image or link, and no private note or source UUID.

Phase 08 sign-off and approval of report branding, content/disclosure, retention and trusted snapshot wiring remain open. Reviewer approval, PDF integrity and download belong to Session 18. Authenticated HTTP/CSRF, authentic PLogIt/PatchIt evidence and release/security gates remain pending. INT-001 stays PROVISIONAL. Draft PR #9 stacks on unmerged Phase 08 PR #8 and remains unmerged.

## Checkpoints

| JR | Status | Commit |
|---|---|---|
| JR-161 | DONE | [`1c99d3ea3803`](https://github.com/Edison3060/JudgeIt/commit/1c99d3ea3803482c046b7f6ba0fecb7f26999def) |
| JR-162 | IN REVIEW | [`3de27863bfbd`](https://github.com/Edison3060/JudgeIt/commit/3de27863bfbdc739985a78c98944e1c7dae27f88) |
| JR-163 | IN REVIEW | [`95c0000ea459`](https://github.com/Edison3060/JudgeIt/commit/95c0000ea459934c7826c74a804350b4934870d2) |
| JR-164 | IN REVIEW | [`62483b065d30`](https://github.com/Edison3060/JudgeIt/commit/62483b065d308193a87c378725f99edade686896) |
| JR-165 | IN REVIEW | [`05176e727452`](https://github.com/Edison3060/JudgeIt/commit/05176e727452f278ba04b05b24b8b6cab6e01a79) |
| JR-166 | DONE | [`43bdb43a84dc`](https://github.com/Edison3060/JudgeIt/commit/43bdb43a84dcec95e9d9f606550b78884ebfb560) |
| JR-167 | IN REVIEW | [`1dad7fa5e32b`](https://github.com/Edison3060/JudgeIt/commit/1dad7fa5e32b6ae1c722831762ccd0e6306885aa) |
| JR-168 | IN REVIEW | [`cf1d6b94f6ea`](https://github.com/Edison3060/JudgeIt/commit/cf1d6b94f6ea7e3ffba93f992327410ed2ae0ff9) |
| JR-169 | IN REVIEW | [`288eb673ac1b`](https://github.com/Edison3060/JudgeIt/commit/288eb673ac1bfffe3b36d62ef394252a4f2eb05d) |
| JR-170 | IN REVIEW | [`d6cdabf40244`](https://github.com/Edison3060/JudgeIt/commit/d6cdabf40244e637678017f396b9447660ce5ce4) |
