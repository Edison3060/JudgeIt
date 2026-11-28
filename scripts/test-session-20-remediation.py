import json
import sys
import unittest
from datetime import datetime
from decimal import Decimal
from pathlib import Path

from jsonschema import Draft202012Validator, FormatChecker

ROOT = Path(__file__).resolve().parents[1]
CONTRACTS = ROOT / "contracts"
FIXTURES = CONTRACTS / "fixtures/session-20"
sys.path.insert(0, str(ROOT))
from tools.remediation_contract import ContractError, to_patchit_preview


FORMATS = FormatChecker()


@FORMATS.checks("date-time", raises=ValueError)
def valid_calendar_time(value):
    return not isinstance(value, str) or datetime.fromisoformat(value).utcoffset() is not None


class NativeRemediationContractTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        schema = json.loads((CONTRACTS / "remediation-tasks-v1.schema.json").read_bytes())
        Draft202012Validator.check_schema(schema)
        cls.validator = Draft202012Validator(schema, format_checker=FORMATS)
        cls.valid = (FIXTURES / "valid-finalized.json").read_bytes()

    def test_native_reader_preserves_metadata(self):
        batch = json.loads(self.valid, parse_float=Decimal)
        self.validator.validate(batch)
        [task] = batch["tasks"]
        self.assertEqual(task["sourceFindingId"], "33333333-3333-4333-8333-333333333333")
        self.assertEqual(task["sourceLogIds"], ["44444444-4444-4444-8444-444444444444"])
        self.assertEqual(task["assetRef"], "synthetic:server-a")
        self.assertEqual(task["cvssVersion"], "4.0")
        self.assertEqual(task["cvssScore"], Decimal("9.3"))
        self.assertEqual(task["severity"], "CRITICAL")
        self.assertEqual(task["priority"], "HIGH")
        self.assertEqual(task["dueAt"], "2026-12-01T12:00:00.123456789Z")
        self.assertEqual(task["policyVersion"], "sla/7")
        self.assertEqual(task["timezone"], "Asia/Bangkok")

    def test_missing_score_and_non_utc_deadline_fail_schema_validation(self):
        self.assertFalse(self.validator.is_valid(json.loads((FIXTURES / "missing-score.json").read_bytes())))
        for invalid in ("2026-12-01T19:00:00+07:00", "2026-12-01T12:00:00", "2026-02-30T12:00:00Z",
                        "0000-01-01T00:00:00Z", "+10000-01-01T00:00:00Z"):
            with self.subTest(due_at=invalid):
                batch = json.loads(self.valid)
                batch["tasks"][0]["dueAt"] = invalid
                self.assertFalse(self.validator.is_valid(batch))
        self.validator.validate(json.loads(self.valid))

    def test_native_batch_cannot_pass_through_legacy_preview(self):
        with self.assertRaisesRegex(ContractError, "^UNSUPPORTED_SCHEMA_VERSION$"):
            to_patchit_preview(self.valid)


if __name__ == "__main__":
    unittest.main(verbosity=2)
