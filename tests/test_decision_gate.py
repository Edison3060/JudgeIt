import copy
import json
import sys
import unittest
import uuid
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tools"))
from decision_gate import DecisionError, REQUIRED, load, require_approved, validate



class DecisionTests(unittest.TestCase):
    def setUp(self):
        self.doc = load(ROOT / "fixtures/decisions-proposed.json")

    def test_statuses_and_owners(self):
        self.assertEqual(validate(self.doc), REQUIRED)
        with self.assertRaisesRegex(DecisionError, "UNRESOLVED_DECISION"):
            require_approved(self.doc)

    def test_gate_with_approved_fixture(self):
        d = copy.deepcopy(self.doc)
        for row in d["decisions"]:
            row.update(status="APPROVED", approvalRef="owner/approval/2026-11-06", choice="reviewed policy")
        with self.assertRaisesRegex(DecisionError, "UNVERIFIED_OWNER_APPROVAL"):
            require_approved(d)
        self.assertTrue(require_approved(d, approved_refs={item["key"]: item["approvalRef"] for item in d["decisions"]}))

    def test_conflicts_fail_closed(self):
        d = copy.deepcopy(self.doc)
        d["decisions"].append(copy.deepcopy(d["decisions"][0]))
        with self.assertRaisesRegex(DecisionError, "DUPLICATE_OR_UNKNOWN_DECISION"):
            validate(d)

    def test_invalid_approval_and_metadata(self):
        d = copy.deepcopy(self.doc)
        d["decisions"][0]["status"] = "APPROVED"
        with self.assertRaisesRegex(DecisionError, "APPROVAL_REF_REQUIRED"):
            validate(d)
        d["decisions"][0]["approvalRef"] = "owner/approval"
        d["decisions"][0].pop("choice", None)
        with self.assertRaisesRegex(DecisionError, "APPROVED_CHOICE_REQUIRED"):
            validate(d)
        d["decisions"][0]["choice"] = "explicit"
        d["decisions"][0]["version"] = True
        with self.assertRaisesRegex(DecisionError, "INVALID_DECISION_VERSION_NUMBER"):
            validate(d)

    def test_missing_privacy_blocks(self):
        d = copy.deepcopy(self.doc)
        d["decisions"] = [x for x in d["decisions"] if x["key"] != "evidencePrivacy"]
        with self.assertRaisesRegex(DecisionError, "MISSING_DECISION"):
            require_approved(d)

    def test_unapproved_reference_forbidden(self):
        d = copy.deepcopy(self.doc)
        d["decisions"][0]["approvalRef"] = "fake/approval"
        with self.assertRaisesRegex(DecisionError, "UNAPPROVED_REF_FORBIDDEN"):
            validate(d)

    def test_unknown_gate_rejected(self):
        with self.assertRaisesRegex(DecisionError, "UNKNOWN_GATE_KEY"):
            require_approved(self.doc, frozenset({"unknown"}))

    def test_duplicate_json_keys_rejected(self):
        import tempfile
        with tempfile.TemporaryDirectory() as d:
            p = Path(d)/"doc.json"
            p.write_text('{"schemaVersion":"judgeit.decisions.v1","schemaVersion":"v2"}')
            with self.assertRaisesRegex(DecisionError, "DUPLICATE_JSON_KEY"):
                load(p)



if __name__ == "__main__":
    unittest.main()
