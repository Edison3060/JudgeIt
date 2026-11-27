import json
import sys
import unittest
from decimal import Decimal
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT))

from tools.remediation_contract import ContractError, MAX_BYTES, to_patchit_preview, validate

FIXTURES = ROOT / "contracts" / "fixtures" / "session-19"


class RemediationContractTest(unittest.TestCase):
    def setUp(self):
        self.raw = (FIXTURES / "valid-producer.json").read_bytes()

    def test_producer_envelope_retains_original_identifiers(self):
        batch = validate(self.raw)
        self.assertEqual(batch["generatedAt"], "2026-11-27T14:00:00Z")
        self.assertEqual(batch["exportId"], "22222222-2222-4222-8222-222222222222")
        self.assertEqual(batch["tasks"][0]["sourceFindingId"], "33333333-3333-4333-8333-333333333333")
        self.assertEqual(batch["tasks"][0]["sourceLogIds"], ["44444444-4444-4444-8444-444444444444"])
        self.assertEqual(batch["tasks"][0]["cvssScore"], Decimal("9.8"))

    def test_preview_changes_only_version_and_envelope_timestamp(self):
        producer = json.loads(self.raw, parse_float=Decimal)
        projected = to_patchit_preview(self.raw)
        preview = json.loads(projected, parse_float=Decimal)
        producer.pop("generatedAt")
        producer["schemaVersion"] = "patchit-judgeit/0"
        self.assertEqual(preview, producer)
        self.assertEqual(to_patchit_preview(self.raw), projected)

    def test_two_assets_retain_shared_finding_and_provenance(self):
        batch = json.loads(to_patchit_preview((FIXTURES / "two-assets.json").read_bytes()))
        first, second = batch["tasks"]
        self.assertEqual(first["assetRef"], "synthetic:server-a")
        self.assertEqual(second["assetRef"], "synthetic:server-b")
        self.assertEqual(first["sourceFindingId"], second["sourceFindingId"])
        self.assertEqual(first["sourceLogIds"], second["sourceLogIds"])

    def test_duplicate_finding_asset_pair_is_rejected_even_if_other_fields_differ(self):
        batch = json.loads(self.raw)
        batch["tasks"].append({**batch["tasks"][0], "dueAt": "2026-12-01T00:00:00Z"})
        with self.assertRaisesRegex(ContractError, "^DUPLICATE_FINDING_ASSET$"):
            to_patchit_preview(json.dumps(batch).encode("utf-8"))

    def test_rejects_invalid_contract_fields(self):
        cases = {
            "malformed UUID": (b"33333333-3333-4333-8333-333333333333", b"3-3-3-3-3", "INVALID_CONTRACT"),
            "timestamp": (b"2026-11-27", b"2026-02-30", "INVALID_CONTRACT"),
            "nonfinite": (b"9.8", b"NaN", "NONFINITE_NUMBER"),
            "infinity": (b"9.8", b"Infinity", "NONFINITE_NUMBER"),
            "number exponent": (b"9.8", b"1e99999999999999999999999999999", "INVALID_NUMBER"),
            "score precision": (b"9.8", b"9.800000000000000000000000000001", "INVALID_SCORE_PRECISION"),
            "extra raw evidence": (b'"dueAt":', b'"rawLog":"private","dueAt":', "INVALID_CONTRACT"),
            "duplicate field": (b'"dueAt":', b'"dueAt":null,"dueAt":', "DUPLICATE_JSON_KEY"),
        }
        for name, (before, after, error) in cases.items():
            with self.subTest(name=name):
                with self.assertRaisesRegex(ContractError, f"^{error}$"):
                    to_patchit_preview(self.raw.replace(before, after))

    def test_rejects_unknown_version_oversize_and_invalid_utf8(self):
        batch = json.loads(self.raw)
        batch["tasks"] *= 1001
        cases = (
            ((FIXTURES / "invalid-version.json").read_bytes(), "UNSUPPORTED_SCHEMA_VERSION"),
            (json.dumps(batch).encode("utf-8"), "INVALID_CONTRACT"),
            (b" " * (MAX_BYTES + 1), "INVALID_PAYLOAD_SIZE"),
            (b"\xff", "INVALID_JSON"),
        )
        baseline = to_patchit_preview(self.raw)
        for raw, error in cases:
            with self.assertRaisesRegex(ContractError, f"^{error}$"):
                to_patchit_preview(raw)
            self.assertEqual(to_patchit_preview(self.raw), baseline)


if __name__ == "__main__":
    unittest.main(verbosity=2)
