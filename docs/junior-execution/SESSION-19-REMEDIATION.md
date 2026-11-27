# Session 19 remediation contract evidence

Phase 10 stacks on Phase 09 at `3968996e35be919245768e96e94fe696aa80e77f`. Original roadmap and live GitHub controller govern JR-181 through JR-190.


## JR-181

DONE. Inventory producer schema prerequisites

Verified absence of JudgeIt’s producer schema and exporter at the Phase 09 head. Existing scoped Finding and FindingIdentity types preserve distinct organization, client and finding identifiers. Provisional CVSS/SLA and report approval exist, along with an opaque OfflineAppHandoff staging port. PatchIt phase 09 at `1365a942174fb221b769eac1f4b9b83f881b7153` has a strict TaskParser, explicit tenant/issuer binding and staged imports. It rejects additional root fields, including generatedAt. The latest parser accepts patchit-judgeit/0 and /1. Source inventory used GitHub Git Trees and exact-commit file reads for both repositories. Phase 09 release sign-off, approved producer fields, finalized source snapshot, privacy decision and trusted issuer/tenant registry remain open and belong to the JudgeIt and PatchIt owners. Database scope unchanged. No executable change in this checkpoint.


## JR-182

IN REVIEW. Specify provisional producer envelope and examples

Draft 2020-12 schema and positive/negative synthetic fixtures added under `contracts/`. The envelope carries schemaVersion, sourceApp, producerNamespace, tenantId, exportId, generatedAt and task rows. Require canonical lowercase UUID strings and at least one original source-log UUID. The synthetic CVSS v3.1 fields follow the existing PatchIt parser. The approved producer schema, tenant binding and release decisions remain open. Validation is recorded by JR-183–185. INT-002 records version reconciliation.
