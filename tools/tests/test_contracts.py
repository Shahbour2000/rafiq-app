import copy
import sys
import unittest
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent))
import check_contracts as cc  # noqa: E402
import derive_limits as dl  # noqa: E402

ROOT = HERE.parent.parent


class Contracts(unittest.TestCase):
    def test_repository_contracts_are_consistent(self):
        self.assertEqual(cc.main(["x", str(ROOT)]), 0)

    def test_limits_follow_schema(self):
        limits = dl.compute(ROOT)
        self.assertGreater(limits["digest"]["onboarding"]["limitBytes"], limits["digest"]["weekly"]["limitBytes"])
        self.assertGreater(limits["digest"]["weekly"]["limitBytes"], limits["digest"]["daily"]["limitBytes"])
        for entry in list(limits["digest"].values()) + list(limits["answer"].values()):
            self.assertGreaterEqual(entry["limitBytes"], entry["worstCaseBytes"] * 1.25)
            self.assertEqual(entry["limitBytes"] % 1024, 0)

    def test_unbounded_string_is_rejected(self):
        with self.assertRaises(Exception):
            dl.worst({"type": "string"}, {})

    def test_digest_day_count_per_kind(self):
        doc = cc.load(ROOT / "shared/contracts/fixtures/digest/valid/daily.json")
        self.assertEqual(cc.digest_semantics(doc), [])
        doc2 = copy.deepcopy(doc)
        doc2["kind"] = "onboarding"
        doc2["days"] = [doc["days"][0]] * 15
        self.assertTrue(cc.digest_semantics(doc2))


if __name__ == "__main__":
    unittest.main()
