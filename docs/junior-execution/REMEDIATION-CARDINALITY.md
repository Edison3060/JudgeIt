# Provisional remediation asset cardinality

Model one outbound row per JudgeIt finding UUID and explicitly bound asset reference. PatchIt owns durable asset UUIDs and ticket creation. JudgeIt matches against a supplied, trusted mapping of its local asset UUID to an opaque outbound reference within the organization and client scope. No production mapping authority is assumed. Hostnames, IPs and free-form evidence never supply identity.

The mapper accepts a scoped finding, its existing provenance links and local asset UUIDs. It retains only native finding UUID, original source-log UUIDs and the exact bound reference. It rejects foreign finding/link scope, missing bindings, repeated IDs or pairs, one local asset with multiple references, and one reference mapped to multiple local assets. Errors are scalar categories and the mapper returns the whole immutable list only after every check succeeds. There's no database, file, network or ticket write. A 1,000-row cap matches the provisional consumer.

The vetted example is one finding linked to two explicitly bound asset references. Both rows retain the original log IDs. PatchIt can review two distinct local asset candidates if trusted bindings exist. Approval of the existing PatchIt identity direction does not sign this JudgeIt wire format, trusted mappings, re-export behavior or production disclosure.

JudgeIt's existing scoring engine records CVSS 4.0. The PatchIt /0 preview fixture supplies synthetic CVSS 3.1, and a production conversion or reinterpretation would be unsafe. JR-191 onward owns scoring, deadline and finalized-only export integration. Rollback is a revert of this isolated mapper and tests.
