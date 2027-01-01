import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent))
import check_room_schema as rs  # noqa: E402

FIVE = "core/data/schemas/com.rafiq.app.core.data.userdata.UserDatabase/5.json"
SIX = FIVE.replace("5.json", "6.json")


class Schema(unittest.TestCase):
    def setUp(self):
        tmp = tempfile.TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        self.root = Path(tmp.name)
        self.git("init", "-q")

    def git(self, *args):
        subprocess.run(["git", "-c", "user.name=t", "-c", "user.email=t@example.invalid", *args],
                       cwd=self.root, check=True, capture_output=True)

    def write(self, rel, text):
        path = self.root / rel
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(text, encoding="utf-8")

    def commit(self, rel, text):
        self.write(rel, text)
        self.git("add", rel)
        self.git("commit", "-qm", rel)

    def test_a_committed_schema_the_build_did_not_change_passes(self):
        self.commit(FIVE, "{}")
        self.assertEqual(([], []), rs.check(self.root))

    def test_a_committed_schema_that_changed_is_a_problem(self):
        self.commit(FIVE, "{}")
        self.write(FIVE, '{"changed": true}')
        problems, notes = rs.check(self.root)
        self.assertEqual(1, len(problems))
        self.assertIn(FIVE, problems[0])
        self.assertEqual([], notes)

    def test_a_committed_schema_that_is_gone_is_a_problem(self):
        self.commit(FIVE, "{}")
        (self.root / FIVE).unlink()
        self.assertEqual(1, len(rs.check(self.root)[0]))

    def test_a_schema_not_committed_yet_is_only_noted(self):
        self.commit(FIVE, "{}")
        self.write(SIX, "{}")
        problems, notes = rs.check(self.root)
        self.assertEqual([], problems)
        self.assertEqual(1, len(notes))
        self.assertIn(SIX, notes[0])

    def test_a_build_that_wrote_nothing_is_a_problem(self):
        self.assertEqual(1, len(rs.check(self.root)[0]))

    def test_a_folder_that_is_no_repository_is_an_error(self):
        with tempfile.TemporaryDirectory() as plain:
            with self.assertRaises(subprocess.CalledProcessError):
                rs.check(Path(plain))


if __name__ == "__main__":
    unittest.main()
