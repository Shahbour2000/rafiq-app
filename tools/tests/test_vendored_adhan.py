"""The vendored Adhan sources are what their record says (docs/DECISIONS/0031)."""
import hashlib
import re
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
VENDORED = ROOT / "core/domain/src/main/kotlin/com/batoulapps/adhan2"
ROW = re.compile(r"^\| `([^`]+\.kt)` \| `([0-9a-f]{40})` \| `([0-9a-f]{40})` \| (unchanged|changed) \|$", re.M)


def blob_id(path):
    """Git's id of the file, so that a reader can compare it with the upstream tree."""
    data = path.read_bytes().replace(b"\r\n", b"\n")
    return hashlib.sha1(b"blob %d\0" % len(data) + data).hexdigest()


class VendoredAdhanTest(unittest.TestCase):
    def rows(self):
        return ROW.findall((VENDORED / "UPSTREAM.md").read_text(encoding="utf-8"))

    def test_every_source_file_is_recorded_and_nothing_else(self):
        present = sorted(p.relative_to(VENDORED).as_posix() for p in VENDORED.rglob("*.kt"))
        self.assertTrue(present)
        self.assertEqual(present, sorted(row[0] for row in self.rows()))

    def test_each_file_is_the_recorded_one(self):
        for name, upstream, here, state in self.rows():
            with self.subTest(name):
                self.assertEqual(here, blob_id(VENDORED / name))
                self.assertEqual(state == "unchanged", upstream == here)

    def test_the_licence_travels_with_the_sources(self):
        licence = (VENDORED / "LICENSE").read_text(encoding="utf-8")
        self.assertIn("Copyright (c) 2016 Batoul Apps", licence)
        self.assertIn("The above copyright notice and this permission notice shall be included", licence)

    def test_the_published_artifact_is_not_a_dependency(self):
        for name in ("gradle/libs.versions.toml", "core/domain/build.gradle.kts"):
            self.assertNotIn("batoulapps", (ROOT / name).read_text(encoding="utf-8"), name)


if __name__ == "__main__":
    unittest.main()
