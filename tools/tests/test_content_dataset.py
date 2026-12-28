"""The real content under content/ (not the fixtures): it must always build, and its context vocabulary must
follow plan section 9 and decision 0011. These tests read structure only and quote no religious text."""
import json
import re
import sys
import tempfile
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent.parent
sys.path.insert(0, str(ROOT / "tools"))
import build_content as bc  # noqa: E402

CONTENT = ROOT / "content"
MOODS = ROOT / "shared/contracts/docs/MOOD_STATES.md"


def files():
    return sorted(p for p in CONTENT.rglob("*.json") if "schema" not in p.relative_to(CONTENT).parts)


def rows(section):
    return [row for f in files() for row in json.loads(f.read_text(encoding="utf-8")).get(section, [])]


class Dataset(unittest.TestCase):
    def test_the_real_content_builds(self):
        self.assertTrue(files(), "content/ holds no content file")
        with tempfile.TemporaryDirectory() as d:
            out = Path(d) / "content.db"
            bc.build([str(f) for f in files()], out)
            self.assertTrue(out.is_file())

    def test_the_state_tags_are_the_five_moods_with_their_agreed_labels(self):
        agreed = {code: (ar, en) for code, ar, en in
                  re.findall(r"^\| `(\w+)` \| (\S+) \| (\w+) \|$", MOODS.read_text(encoding="utf-8"), re.M)}
        found = {t["key"]: (t["names"]["ar"], t["names"]["en"]) for t in rows("contextTags")
                 if t["facetKey"] == "state"}
        self.assertEqual(5, len(agreed))
        self.assertEqual(agreed, found)

    def test_every_facet_and_tag_is_named_in_both_languages_and_its_facet_exists(self):
        facets = {f["key"] for f in rows("contextFacets")}
        self.assertTrue(facets)
        for row in rows("contextFacets") + rows("contextTags"):
            with self.subTest(key=row["key"]):
                self.assertEqual({"ar", "en"}, set(row["names"]))
        for tag in rows("contextTags"):
            self.assertIn(tag["facetKey"], facets, tag["key"])

    def test_the_recorded_licences(self):
        # Decision 0014 section 5. A pending licence keeps its texts out of every build.
        found = {row["key"]: (row["permissionStatus"], row["allowsBundling"], row["allowsOfflineCopy"])
                 for row in rows("licences")}
        self.assertEqual({"tanzil": ("cleared", True, True), "sunnah_com": ("pending", False, False),
                          "quranenc_rowwad": ("pending", False, False)}, found)
        for row in rows("licences"):
            for field in ("evidenceUrl", "reviewedOn", "evidenceSummary"):
                self.assertTrue(row.get(field, "").strip(), f"{row['key']} has no {field}")

    def test_the_three_essential_occasions_exist(self):
        # Decision 0013: morning, evening and before sleep are the baseline.
        self.assertLessEqual({"morning", "evening", "before_sleep"}, {o["key"] for o in rows("occasions")})


if __name__ == "__main__":
    unittest.main()
