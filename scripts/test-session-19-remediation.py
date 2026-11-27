import json
import sys
import unittest
from decimal import Decimal
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT))

from tools.remediation_contract import to_patchit_preview, validate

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


if __name__ == "__main__":
    unittest.main(verbosity=2)
