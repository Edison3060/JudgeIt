import hashlib
import json
import sys
import unittest
from pathlib import Path

from jsonschema import Draft202012Validator, FormatChecker

ROOT = Path(__file__).resolve().parents[1]
CONTRACTS = ROOT / "contracts"
FIXTURES = CONTRACTS / "fixtures/session-23"
sys.path.insert(0, str(ROOT))

from tools.research_legacy import ContractError as LegacyError
from tools.research_legacy import ImportContext, stage
from tools.remediation_contract import ContractError as RemediationError
from tools.remediation_contract import to_resolve_preview, validate as validate_legacy_remediation


RESEARCH_INPUT = FIXTURES / "research-legacy-synthetic.json"
SOURCE_LOG_ID = "44444444-4444-4444-8444-444444444444"
SYNTHETIC_SCOPE = ImportContext(
    "11111111-1111-4111-8111-111111111111",
    "66666666-6666-4666-8666-666666666666",
    "77777777-7777-4777-8777-777777777777",
    "research-synthetic",
)


def validator(name):
    schema = json.loads((CONTRACTS / name).read_bytes())
    Draft202012Validator.check_schema(schema)
    return Draft202012Validator(schema, format_checker=FormatChecker())


class LegacyEvidenceFixtureTest(unittest.TestCase):
    def test_legacy_shape_retains_ids_and_discloses_absence(self):
        raw = RESEARCH_INPUT.read_bytes()
        validator("research-legacy-v0.schema.json").validate(json.loads(raw))
        result = stage(raw, SYNTHETIC_SCOPE)

        self.assertEqual(result.context, SYNTHETIC_SCOPE)
        self.assertEqual(result.source_engagement_id, 42)
        self.assertEqual(result.source_sha256, hashlib.sha256(raw).hexdigest())
        self.assertEqual((result.selected_log_count, result.producer_total_log_count, result.omitted_log_count), (2, 4, 2))
        self.assertEqual(
            [(log.source_log_id, log.review_state) for log in result.evidence],
            [(SOURCE_LOG_ID, "APPROVED"), ("55555555-5555-4555-8555-555555555555", "EXPORTED")],
        )
        self.assertTrue(result.missing_attachment_bytes)
        self.assertEqual(result.evidence[0].attachment_filenames, ("screenshot.png",))
        for log in result.evidence:
            self.assertEqual(log.log_sha256, hashlib.sha256(log.raw_log_json).hexdigest())

    def test_invalid_legacy_inputs_are_rejected_without_changing_the_fixture(self):
        raw = RESEARCH_INPUT.read_bytes()
        initial = stage(raw, SYNTHETIC_SCOPE)
        cases = {
            "UNSUPPORTED_PRODUCER_VERSION": lambda payload: payload.update(schemaVersion="future"),
            "INVALID_LOG_COUNT": lambda payload: payload.update(totalLogCount=1),
            "DUPLICATE_LOG_ID": lambda payload: payload["logs"][1].update(id=SOURCE_LOG_ID),
            "LOG_NOT_EXPORTABLE": lambda payload: payload["logs"][0].update(reviewState="DRAFT"),
            "UNSUPPORTED_ATTACHMENT_CLAIM": lambda payload: payload["logs"][0].update(contentHash="unverified"),
        }
        for code, modify in cases.items():
            with self.subTest(code=code):
                payload = json.loads(raw)
                modify(payload)
                with self.assertRaisesRegex(LegacyError, "^" + code + "$"):
                    stage(json.dumps(payload).encode(), SYNTHETIC_SCOPE)

        self.assertEqual(stage(raw, SYNTHETIC_SCOPE), initial)
        self.assertEqual(RESEARCH_INPUT.read_bytes(), raw)

    def test_changed_material_does_not_share_the_original_fingerprint(self):
        raw = RESEARCH_INPUT.read_bytes()
        changed = raw.replace(b"Sample finding", b"Changed synthetic finding")
        original = stage(raw, SYNTHETIC_SCOPE)
        candidate = stage(changed, SYNTHETIC_SCOPE)

        self.assertEqual(candidate.evidence[0].source_log_id, original.evidence[0].source_log_id)
        self.assertNotEqual(candidate.source_sha256, original.source_sha256)
        self.assertNotEqual(candidate.evidence[0].log_sha256, original.evidence[0].log_sha256)
        self.assertEqual(candidate.evidence[1], original.evidence[1])


class RemediationFixtureTest(unittest.TestCase):
    def test_native_fixture_retains_cvss_and_exact_sla_fields(self):
        raw = (CONTRACTS / "fixtures/session-20/valid-finalized.json").read_bytes()
        batch = json.loads(raw)
        validator("remediation-tasks-v1.schema.json").validate(batch)
        [task] = batch["tasks"]
        self.assertEqual(task["sourceFindingId"], "33333333-3333-4333-8333-333333333333")
        self.assertEqual(task["sourceLogIds"], [SOURCE_LOG_ID])
        self.assertEqual(task["assetRef"], "synthetic:server-a")
        self.assertTrue(task["cvssVector"].startswith("CVSS:4.0/"))
        self.assertEqual(task["dueAt"], "2026-12-01T12:00:00.123456789Z")
        self.assertEqual(task["priority"], "HIGH")
        self.assertEqual(task["policyVersion"], "sla/7")
        self.assertEqual(task["timezone"], "Asia/Bangkok")
        with self.assertRaisesRegex(RemediationError, "^UNSUPPORTED_SCHEMA_VERSION$"):
            to_resolve_preview(raw)

    def test_legacy_projection_preserves_ids_assets_vector_and_due_date(self):
        raw = (FIXTURES / "rescore-legacy-synthetic.json").read_bytes()
        source = validate_legacy_remediation(raw)
        projection = json.loads(to_resolve_preview(raw))
        self.assertEqual(projection["schemaVersion"], "resolve-rescore/0")
        self.assertNotIn("generatedAt", projection)
        self.assertEqual(projection["tenantId"], source["tenantId"])
        self.assertEqual(projection["exportId"], source["exportId"])
        self.assertEqual(len(projection["tasks"]), 2)
        for row, asset in zip(projection["tasks"], ("synthetic:server-a", "synthetic:server-b"), strict=True):
            self.assertEqual(row["sourceFindingId"], "33333333-3333-4333-8333-333333333333")
            self.assertEqual(row["sourceLogIds"], [SOURCE_LOG_ID])
            self.assertEqual(row["assetRef"], asset)
            self.assertTrue(row["cvssVector"].startswith("CVSS:3.1/"))
            self.assertEqual(row["cvssScore"], 9.8)
            self.assertEqual(row["dueAt"], "2026-12-01T12:00:00Z")


if __name__ == "__main__":
    unittest.main(verbosity=2)
