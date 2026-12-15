import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent))
import check_strings as cs  # noqa: E402


def write(root: Path, rel: str, text: str):
    p = root / rel
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(text, encoding="utf-8")


class KotlinScan(unittest.TestCase):
    def scan(self, kotlin: str, allow=frozenset()):
        with tempfile.TemporaryDirectory() as d:
            root = Path(d)
            write(root, "app/src/main/java/A.kt", kotlin)
            return cs.scan_kotlin(root, allow)

    def test_clean_source_passes(self):
        self.assertEqual(self.scan('Text(text = stringResource(R.string.a))\nText(stringResource(R.string.b))'), [])

    def test_literal_in_text_call_fails(self):
        self.assertEqual(len(self.scan('Text("Hello")')), 1)

    def test_literal_named_text_fails(self):
        self.assertEqual(len(self.scan('Text(text = "Hello")')), 1)

    def test_arabic_literal_fails(self):
        self.assertEqual(len(self.scan('Text("مرحبا")')), 1)

    def test_content_description_fails(self):
        self.assertEqual(len(self.scan('Icon(contentDescription = "Close")')), 1)

    def test_toast_fails(self):
        self.assertEqual(len(self.scan('Toast.makeText(ctx, "Saved", 0)')), 1)

    def test_literal_without_letters_passes(self):
        self.assertEqual(self.scan('Text("•")\nText("")\nText("123")'), [])

    def test_commented_literal_is_ignored(self):
        self.assertEqual(self.scan('// Text("Hello")\n/* Text("Hello") */'), [])

    def test_line_number_survives_comments(self):
        out = self.scan('/* a\nb */\nText("Hello")')
        self.assertTrue(out[0].startswith("app/src/main/java/A.kt:3:"), out)

    def test_allowlist_suppresses(self):
        out = self.scan('Text("Hello")', allow={"app/src/main/java/A.kt|Hello"})
        self.assertEqual(out, [])

    def test_tag_and_log_literals_pass(self):
        self.assertEqual(self.scan('Log.d("Tag", "message")\nval k = "key_name"'), [])


class Parity(unittest.TestCase):
    def build(self, default: str, arabic: str):
        d = tempfile.TemporaryDirectory()
        root = Path(d.name)
        write(root, "res/values/strings.xml", f"<resources>{default}</resources>")
        write(root, "res/values-ar/strings.xml", f"<resources>{arabic}</resources>")
        return d, root / "res"

    def test_matching_files_pass(self):
        d, res = self.build('<string name="a">A</string>', '<string name="a">ا</string>')
        self.assertEqual(cs.check_parity(res), [])
        d.cleanup()

    def test_missing_arabic_fails(self):
        d, res = self.build('<string name="a">A</string><string name="b">B</string>', '<string name="a">ا</string>')
        self.assertEqual(len(cs.check_parity(res)), 1)
        d.cleanup()

    def test_extra_arabic_fails(self):
        d, res = self.build('<string name="a">A</string>', '<string name="a">ا</string><string name="z">ز</string>')
        self.assertEqual(len(cs.check_parity(res)), 1)
        d.cleanup()

    def test_untranslatable_is_exempt(self):
        d, res = self.build('<string name="a">A</string><string name="n" translatable="false">N</string>', '<string name="a">ا</string>')
        self.assertEqual(cs.check_parity(res), [])
        d.cleanup()


class Cli(unittest.TestCase):
    def test_exit_codes(self):
        with tempfile.TemporaryDirectory() as d:
            root = Path(d)
            write(root, "app/src/main/java/A.kt", 'Text(stringResource(R.string.a))')
            self.assertEqual(cs.main(["x", str(root)]), 0)
            write(root, "app/src/main/java/A.kt", 'Text("Hello")')
            self.assertEqual(cs.main(["x", str(root)]), 1)


if __name__ == "__main__":
    unittest.main()
