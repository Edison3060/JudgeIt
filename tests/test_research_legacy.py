import copy
import json
import sys
import unittest
import uuid
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tools"))
from research_legacy import ContractError, ImportContext, stage

ORG = "53f2d3a5-2a98-45ca-9ce5-8c78b9b21110"
CLIENT = "53f2d3a5-2a98-45ca-9ce5-8c78b9b21111"
ENG = "53f2d3a5-2a98-45ca-9ce5-8c78b9b21112"
CTX = ImportContext(ORG, CLIENT, ENG, "research-local")


class LegacyTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.empty = (ROOT / "fixtures/research-empty.json").read_bytes()
        cls.multi = (ROOT / "fixtures/research-multilog.json").read_bytes()

    def check_reject(self, value, code="INVALID_JSON"):
        with self.assertRaisesRegex(ContractError, code):
            stage(value, CTX)

    def test_empty(self):
        out = stage(self.empty, CTX)
        self.assertEqual(out.selected_log_count, 0)
        self.assertFalse(out.missing_attachment_bytes)
        self.assertEqual(out.omitted_log_count, 0)

    def test_multilog_preserves_uuid_and_missing_attachments(self):
        out = stage(self.multi, CTX)
        self.assertEqual(out.selected_log_count, 2)
        self.assertEqual(out.omitted_log_count, 2)
        self.assertEqual(out.evidence[0].source_log_id, "53f2d3a5-2a98-45ca-9ce5-8c78b9b21100")
        self.assertEqual(out.evidence[0].attachment_filenames, ("screenshot.png",))
        self.assertTrue(out.missing_attachment_bytes)
        self.assertEqual(out.context.organization_id, ORG)
        self.assertEqual(json.loads(out.evidence[0].raw_log_json)["description"], "**untrusted markdown**")
        self.assertEqual(len(out.source_sha256), 64)

    def test_negative_envelopes(self):
        for v, code in ((b"", "INVALID_SIZE"), (b"x"*2_000_001, "INVALID_SIZE"),
                        (b"{", "INVALID_JSON"), (b"\xff", "INVALID_JSON"),
                        (b'{"engagementId":1,"engagementId":1}', "DUPLICATE_JSON_KEY"),
                        (b'{"test":NaN}', "INVALID_JSON_CONSTANT")):
            with self.subTest(code=code):
                self.check_reject(v, code)

    def test_invalid_context(self):
        for ctx in (ImportContext("no", CLIENT, ENG, "p"), ImportContext(ORG, CLIENT, ENG, "../evil")):
            with self.assertRaises(ContractError):
                stage(self.empty, ctx)

    def test_invalid_records(self):
        base = json.loads(self.multi)
        variants = []
        for key, value, code in (("schemaVersion", "v99", "UNSUPPORTED_PRODUCER_VERSION"),
                                 ("totalLogCount", 1, "INVALID_LOG_COUNT"),
                                 ("engagementId", True, "INVALID_SOURCE_ENGAGEMENT"),
                                 ("exportedAt", "2026-11-06", "INVALID_TIMESTAMP")):
            v = copy.deepcopy(base)
            v[key] = value
            variants.append((v, code))
        for key, value, code in (("reviewState", "DRAFT", "LOG_NOT_EXPORTABLE"),
                                 ("id", "bad", "INVALID_LOG_ID"),
                                 ("createdAt", None, "INVALID_TIMESTAMP"),
                                 ("attachmentFilenames", ["../secret"], "UNSAFE_ATTACHMENT_NAME"),
                                 ("attachmentBytes", "fake", "UNSUPPORTED_ATTACHMENT_CLAIM"),
                                 ("tags", None, "INVALID_TAGS")):
            v = copy.deepcopy(base)
            v["logs"][0][key] = value
            variants.append((v, code))
        dup = copy.deepcopy(base)
        dup["logs"][1]["id"] = dup["logs"][0]["id"]
        variants.append((dup, "DUPLICATE_LOG_ID"))
        for obj, code in variants:
            with self.subTest(code=code):
                self.check_reject(json.dumps(obj).encode(), code)

    def test_json_size_is_bounded_before_parse(self):
        self.check_reject(b" " * 2_000_001, "INVALID_SIZE")



if __name__ == "__main__":
    unittest.main()
