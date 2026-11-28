# Session 20 remediation export evidence

Scope is JR-191–JR-200 on the existing Phase 10 branch, stacked on Phase 09 in [draft PR #10](https://github.com/Edison3060/JudgeIt/pull/10). Production starts at V1 and V2–V13 remain disposable test migrations. INT-001 and INT-002 are provisional.

## JR-191

Inventory scoring priority and deadline prerequisites. **DONE**. Reviewed Phase 10 baseline `657b58a4491042ee996061e24a13df935add9af1`, product and suite specs, CvssAssessment, CvssValidator, FindingPriority, test-only SlaPresentation, and the current /0 schema and adapter. Git Trees showed the proposed RemediationTaskExport DTO is absent. Existing CVSS is 4.0 and uses explicit nomenclature, local priority is independently reasoned, and deadline projection carries exact UTC instants and a policy zone. PatchIt TaskParser and SLA schema at `1365a942174fb221b769eac1f4b9b83f881b7153` require 3.1 and enforce an exact field set. Wire compatibility, authoritative deadline/snapshot wiring, priority rationale disclosure, and trusted tenant/issuer and asset bindings require JudgeIt and PatchIt owner decisions. No executable or migration change in this source-only inventory.

## JR-192

Specify native CVSS and SLA export contract. **IN REVIEW**. Added the provisional judgeit-remediation/1 schema and synthetic valid/missing-score JSON fixtures. Draft 2020-12 validation with Python jsonschema 4.26.0 accepted the valid file and rejected the missing base score. The native boundary preserves CVSS 4.0 version, validated vector, nomenclature, both scores, derived severity and independent priority; carries explicitly prepared disclosure copy and exact UTC deadline and source-event instants, policy version and named zone. The synthetic /0 adapter remains separate. Owner approval of the version, disclosure, authority bindings and PatchIt native compatibility remains open.
