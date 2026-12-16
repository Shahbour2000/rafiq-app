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


class WhatWentWrong(unittest.TestCase):
    LOG = """noise 1
> Configure project :app
FAILURE: Build failed with an exception.

* What went wrong:
Plugin [id: 'org.jetbrains.kotlin.jvm', version: '2.5.0', apply: false] was not found in any of the following sources:

- Plugin Repositories (could not resolve plugin artifact 'org.jetbrains.kotlin.jvm:org.jetbrains.kotlin.jvm.gradle.plugin:2.5.0')
  Searched in the following repositories:
    Google
Caused by: java.net.SocketTimeoutException: Read timed out

* Try:
> Run with --info
"""

    def test_block_captured_with_cause(self):
        blocks = ca.what_went_wrong(self.LOG.splitlines())
        self.assertEqual(len(blocks), 1)
        self.assertIn("could not resolve plugin artifact", blocks[0])
        self.assertIn("SocketTimeoutException", blocks[0])
        self.assertNotIn("Run with --info", blocks[0])

    def test_block_comes_first_in_picks(self):
        picked = ca.pick(self.LOG.splitlines())
        self.assertIn("SocketTimeoutException", picked[0])
        self.assertLessEqual(len(picked), ca.LIMIT)

    def test_block_is_size_limited(self):
        long_log = ["* What went wrong:"] + ["x" * 200] * 200 + ["* Try:"]
        block = ca.what_went_wrong(long_log)[0]
        self.assertLessEqual(len(block), ca.BLOCK_CHARS)


class SizeReport(unittest.TestCase):
    def test_report_lists_file(self):
        with tempfile.TemporaryDirectory() as d:
            apk = Path(d) / "x.apk"
            with zipfile.ZipFile(apk, "w") as z:
                z.writestr("a", "1" * 10)
            self.assertIn("`x.apk`", asr.report([apk]))


if __name__ == "__main__":
    unittest.main()


class JunitSummary(unittest.TestCase):
    XML = """<testsuite name="s" tests="2" failures="1"><testcase classname="a.B" name="ok"/>
    <testcase classname="a.B" name="bad"><failure message="language [x]: expected:&lt;ar&gt; but was:&lt;en&gt;">java.lang.AssertionError: boom</failure></testcase></testsuite>"""

    def test_executed_and_failed_tests_reported(self):
        import tempfile
        import ci_junit_summary as js
        with tempfile.TemporaryDirectory() as d:
            (Path(d) / "TEST-x.xml").write_text(self.XML, encoding="utf-8")
            cases = js.parse(js.collect([d]))
            md, failed = js.summarise(cases, "T")
        self.assertEqual([c[2] for c in cases], ["PASS", "FAIL"])
        self.assertIn("2 test(s) executed, 1 failed", md)
        self.assertIn("expected:<ar> but was:<en>", md)
        self.assertEqual(len(failed), 1)

    def test_no_results_is_visible(self):
        import ci_junit_summary as js
        md, failed = js.summarise([], "T")
        self.assertIn("No JUnit results found", md)
        self.assertEqual(failed, [])
