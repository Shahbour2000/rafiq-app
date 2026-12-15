import subprocess
import sys
import tempfile
import unittest
import zipfile
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent))
import apk_size_report as asr  # noqa: E402
import ci_annotate as ca  # noqa: E402


class Annotate(unittest.TestCase):
    def test_picks_kotlin_error_and_what_went_wrong(self):
        lines = ["noise", "e: file.kt:3:4 Unresolved reference: x", "* What went wrong:", "Execution failed for task ':app:compileDebugKotlin'."]
        self.assertEqual(len(ca.pick(lines)), 3)

    def test_limit(self):
        self.assertEqual(len(ca.pick([f"e: {i}" for i in range(50)])), 10)

    def test_escape(self):
        self.assertEqual(ca.escape("a%b\nc"), "a%25b%0Ac")

    def test_cli_prints_annotations(self):
        with tempfile.TemporaryDirectory() as d:
            log = Path(d) / "b.log"
            log.write_text("e: A.kt:1:1 boom\n")
            out = subprocess.run([sys.executable, str(HERE.parent / "ci_annotate.py"), str(log)], capture_output=True, text=True).stdout
            self.assertIn("::error title=Gradle failure::e: A.kt:1:1 boom", out)

    def test_missing_log_is_reported(self):
        out = subprocess.run([sys.executable, str(HERE.parent / "ci_annotate.py"), "/nonexistent.log"], capture_output=True, text=True).stdout
        self.assertIn("not found", out)


class SizeReport(unittest.TestCase):
    def test_report_lists_file(self):
        with tempfile.TemporaryDirectory() as d:
            apk = Path(d) / "x.apk"
            with zipfile.ZipFile(apk, "w") as z:
                z.writestr("a", "1" * 10)
            self.assertIn("`x.apk`", asr.report([apk]))


if __name__ == "__main__":
    unittest.main()
