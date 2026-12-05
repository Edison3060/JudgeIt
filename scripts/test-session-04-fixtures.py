from __future__ import annotations

import json
import pathlib
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[1]


def fixture(name: str) -> dict:
    with (ROOT / "fixtures" / name).open(encoding="utf-8") as handle:
        return json.load(handle)


class Session04ContractFixtures(unittest.TestCase):
    def test_domain_positive_preserves_independent_uuid_namespaces(self):
        example = fixture("domain-valid-provisional.json")
        self.assertTrue(example["synthetic"])
        self.assertEqual("judgeit.domain.ci.v0", example["fixture"])
        self.assertEqual(2, len(example["source_log_ids"]))
        self.assertEqual(2, len(example["context"]["engagement_ids"]))
        self.assertNotIn(example["finding_id"], example["source_log_ids"])
        self.assertEqual(len(set(example["source_log_ids"])), 2)

    def test_domain_negative_covers_unsafe_references(self):
        example = fixture("domain-invalid-provisional.json")
        self.assertTrue(example["synthetic"])
        checks = " ".join(example["checks"]).lower()
        for expected in ("duplicate", "orphan", "cross-client", "update", "delete", "truncate"):
            self.assertIn(expected, checks)

    def test_api_positive_v1_json(self):
        example = fixture("api-v1-positive.json")
        self.assertTrue(example["synthetic"])
        self.assertEqual("v1", example["version"])
        self.assertIsNone(example["error"])
        self.assertEqual(0, example["data"]["page"])
        self.assertLessEqual(example["data"]["size"], 100)

    def test_api_negative_has_bounded_failure_contract(self):
        example = fixture("api-v1-invalid.json")
        self.assertTrue(example["synthetic"])
        cases = example["invalidCases"]
        self.assertEqual(6, len(cases))
        self.assertEqual(1_048_577, cases[0]["bytes"])
        self.assertEqual(500, cases[-1]["expectedStatus"])
        for case in cases:
            self.assertIn(case["code"], {"BAD_REQUEST", "UNPROCESSABLE_ENTITY", "INTERNAL_ERROR"})
            self.assertIn(case["expectedStatus"], {400, 422, 500})

    def test_openapi_draft_does_not_invent_public_private_routes(self):
        with (ROOT / "contracts/judgeit-api-v1-provisional.openapi.json").open(encoding="utf-8") as handle:
            contract = json.load(handle)
        self.assertEqual("3.1.0", contract["openapi"])
        self.assertEqual(["/api/health"], list(contract["paths"]))
        self.assertIn("ApiEnvelope", contract["components"]["schemas"])
        self.assertEqual(100, contract["components"]["schemas"]["PageBounds"]["properties"]["size"]["maximum"])


if __name__ == "__main__":
    unittest.main()
