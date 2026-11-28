# Session 21 import and application authorization

Phase 11 stacks on draft Phase 10 PR #10, parent `763125d27cb3b6f17f2bede8ae5ae258dfa27727`. Phase 10 acceptance stays open. Migrations V1–V4 are used only where the existing disposable import fixtures require them. There are no new migrations. Builder Lead self-review applies to each checkpoint.

## JR-201

**DONE. Inventory the existing import boundary.**

Reviewed the JudgeIt Product Spec, suite handoff research and active source at Phase 10 head `763125d27cb3b6f17f2bede8ae5ae258dfa27727`. GitHub contents reads verified ImportController (plain Java adapter), SessionMutationGate (2 MiB generic upload), LegacyPLogItParser (2,000,000 bytes, depth 32, 200,000 tokens), ImportAuditService, ImportRepository and the V3–V4 disposable migrations. Declared import length already uses the parser cap. A lengthless stream currently uses the wider generic cap. The UI renders evidence as text via React interpolation. BootstrapSecurity permits GET health only. Owner/security review controls issuer/engagement authority, read deadlines, ingress quotas, privacy and any future archive support. Expected source inventory and missing prereqs, observed by direct branch reads. No runtime acceptance inferred from inventory.

## JR-202

**IN REVIEW. Specify the bounded legacy import contract.**

Use LegacyPLogItParser.MAX_BYTES (2,000,000 bytes) for both declared and streaming imports. Read at most cap plus one byte, return PAYLOAD_TOO_LARGE, and write no journal rows on rejection. Keep strict UTF-8, depth 32, token cap 200,000, bounded strings, attachment basenames and original UUIDs. Preserve Unicode names and Markdown as inert evidence text. Accept only the existing JSON upload representation, and keep archive extraction unsupported. Fixtures will exercise exact-cap padding, original UUIDs/digest, and an over-limit stream. The byte/depth/token bounds limit work per request. Wall-clock read deadlines, concurrent ingress, deployment latency and real producer privacy require owner/security acceptance. Reviewed FasterXML streaming constraints at https://github.com/FasterXML/jackson-core/blob/3.x/src/main/java/tools/jackson/core/StreamReadConstraints.java on 2026-11-28.
