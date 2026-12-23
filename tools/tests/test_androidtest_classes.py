import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import androidtest_classes  # noqa: E402

TEST_FILE = """package com.example.app

import org.junit.Test

class AlphaTest {
    @Test
    fun one() {}
}
"""

SUPPORT_FILE = """package com.example.app

object Support {
    fun help() = 1
}
"""

OTHER_TEST = """package com.example.other

import org.junit.Test

open class BetaTest {
    @Test
    fun two() {}
}
"""


class AndroidTestClassesTest(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.root = Path(self.tmp.name)
        d = self.root / "app/src/androidTest/java/com/example/app"
        d.mkdir(parents=True)
        (d / "AlphaTest.kt").write_text(TEST_FILE, encoding="utf-8")
        (d / "Support.kt").write_text(SUPPORT_FILE, encoding="utf-8")
        d2 = self.root / "app/src/androidTest/java/com/example/other"
        d2.mkdir(parents=True)
        (d2 / "BetaTest.kt").write_text(OTHER_TEST, encoding="utf-8")

    def tearDown(self):
        self.tmp.cleanup()

    def test_lists_every_class_that_declares_a_test(self):
        self.assertEqual(
            ["com.example.app.AlphaTest", "com.example.other.BetaTest"],
            androidtest_classes.test_classes(self.root),
        )

    def test_support_files_without_a_test_are_not_listed(self):
        self.assertNotIn("com.example.app.Support", androidtest_classes.test_classes(self.root))

    def test_exclusion_removes_only_the_named_class(self):
        import io
        from contextlib import redirect_stdout

        out = io.StringIO()
        with redirect_stdout(out):
            code = androidtest_classes.main(
                ["prog", str(self.root), "--exclude", "com.example.app.AlphaTest"]
            )
        self.assertEqual(0, code)
        self.assertEqual("com.example.other.BetaTest", out.getvalue().strip())

    def test_empty_result_is_an_error_not_an_empty_gradle_argument(self):
        code = androidtest_classes.main(
            [
                "prog",
                str(self.root),
                "--exclude",
                "com.example.app.AlphaTest",
                "--exclude",
                "com.example.other.BetaTest",
            ]
        )
        self.assertEqual(2, code)


if __name__ == "__main__":
    unittest.main()
