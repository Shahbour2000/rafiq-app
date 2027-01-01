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


class ComposeScreens(unittest.TestCase):
    """In a file with a @Composable every literal with letters is flagged unless it cannot reach the screen."""

    scan = KotlinScan.scan

    def screen(self, body: str, allow=frozenset()):
        return self.scan("@Composable fun S() {\n" + body + "\n}", allow)

    def test_both_branches_of_a_conditional(self):
        self.assertEqual(len(self.screen('Text(if (a) "Yes" else "No")')), 2)

    def test_elvis_fallback(self):
        self.assertEqual(len(self.screen('Text(text = count ?: "None")')), 1)

    def test_raw_string(self):
        self.assertEqual(len(self.screen('Text("""Raw text""")')), 1)

    def test_own_composable(self):
        self.assertEqual(len(self.screen('Section("My section") {}')), 1)

    def test_literal_held_in_a_variable(self):
        self.assertEqual(len(self.screen('val t = "Held"\nText(t)')), 1)

    def test_words_around_a_template(self):
        self.assertEqual(len(self.screen('Text("$count times")\nText("${a.b} left")')), 2)

    def test_literal_inside_a_template(self):
        self.assertEqual(len(self.screen('Text("${pick("Hidden")}")')), 1)

    def test_bare_template_passes(self):
        self.assertEqual(self.screen('Text("$count")\nText("${a.total} / $max")\nText("\\n\\u0660")'), [])

    def test_text_that_never_reaches_the_screen_passes(self):
        self.assertEqual(
            self.screen(
                '@SuppressLint("ViewConstructor")\nval a = language == "ar"\nLog.e("Tag", "failed: $e")\n'
                'Modifier.testTag("count")\nwhen (k) { "specimen" -> 1\n else -> 2 }'
            ),
            [],
        )

    def test_exemption_does_not_leak_to_the_next_statement(self):
        self.assertEqual(len(self.screen('Log.d("Tag", "m")\nval t = "Visible"')), 1)


class OutsideCompose(unittest.TestCase):
    """Services and plain classes: only literals handed to something the user sees."""

    scan = KotlinScan.scan

    def test_notification_text(self):
        src = (
            'b.setContentTitle("Counter")\nb.setContentText(if (a) "On" else "Off")\n'
            'NotificationChannel(ID, "Floating", 2)\nNotification.Action.Builder(icon, "Close", stop)'
        )
        self.assertEqual(len(self.scan(src)), 5)

    def test_tile_assignment(self):
        self.assertEqual(len(self.scan('tile.label = if (a) "On" else "Off"')), 2)

    def test_identifiers_pass(self):
        self.assertEqual(
            self.scan('private const val ACTION = "com.rafiq.app.STOP"\nval k = "free"\nIntent().setAction("x")'),
            [],
        )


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


class XmlScan(unittest.TestCase):
    ANDROID = 'xmlns:android="http://schemas.android.com/apk/res/android" xmlns:tools="http://schemas.android.com/tools"'

    def scan(self, attributes: str, path="app/src/main/res/layout/a.xml"):
        with tempfile.TemporaryDirectory() as d:
            write(Path(d), path, f"<View {self.ANDROID}>\n<Child {attributes} />\n</View>")
            return cs.scan_xml(Path(d))

    def test_a_literal_the_user_would_read_fails(self):
        for name in ("label", "text", "hint", "title", "description", "summary", "contentDescription"):
            self.assertEqual(1, len(self.scan(f'android:{name}="Hello"')), name)
        self.assertEqual(1, len(self.scan('android:label="رفيق"', "app/src/main/AndroidManifest.xml")))

    def test_the_problem_names_the_file_and_the_text(self):
        found = self.scan('android:text="Hello"')
        self.assertEqual(['app/src/main/res/layout/a.xml: hard-coded UI text "Hello"'], found)

    def test_resources_numbers_and_design_time_text_pass(self):
        for attributes in ('android:text="@string/a"', 'android:text="?attr/b"', 'android:text="0"',
                           'tools:text="Preview"', 'android:name="com.rafiq.app.Main"'):
            self.assertEqual([], self.scan(attributes), attributes)


class Resources(unittest.TestCase):
    def parity(self, english: str, arabic: str):
        with tempfile.TemporaryDirectory() as d:
            res = Path(d) / "res"
            write(res, "values/strings.xml", f"<resources>{english}</resources>")
            write(res, "values-ar/strings.xml", f"<resources>{arabic}</resources>")
            return cs.check_parity(res)

    @staticmethod
    def plural(*quantities, text="%d"):
        items = "".join(f'<item quantity="{q}">{text}</item>' for q in quantities)
        return f'<plurals name="p">{items}</plurals>'

    SIX = ("zero", "one", "two", "few", "many", "other")

    def test_arabic_needs_all_six_plural_forms(self):
        english = self.plural("one", "other")
        self.assertEqual([], self.parity(english, self.plural(*self.SIX)))
        self.assertEqual(["values-ar: plurals 'p' lacks the forms: two, few"],
                         self.parity(english, self.plural("zero", "one", "many", "other")))

    def test_english_needs_one_and_other(self):
        self.assertEqual(["values: plurals 'p' lacks the forms: one"],
                         self.parity(self.plural("other"), self.plural(*self.SIX)))

    def test_a_plural_form_may_leave_the_number_out_but_not_add_one(self):
        english = self.plural("one", "other")
        self.assertEqual([], self.parity(english, self.plural(*self.SIX, text="ذكر")))
        self.assertEqual(1, len(self.parity(english, self.plural(*self.SIX, text="%1$s"))))

    def test_a_translation_takes_the_same_values(self):
        english = '<string name="a">%1$s of %2$d</string>'
        self.assertEqual([], self.parity(english, '<string name="a">%2$d من %1$s</string>'))
        for arabic in ("%1$s", "%1$s من %2$s", "من"):
            self.assertEqual(["values-ar: 'a' does not take the same values as the default"],
                             self.parity(english, f'<string name="a">{arabic}</string>'), arabic)

    def test_numbering_by_position_equals_numbering_by_order(self):
        self.assertEqual([], self.parity('<string name="a">%s %d</string>',
                                         '<string name="a">%1$s %2$d</string>'))

    def test_a_percent_sign_is_not_a_value(self):
        self.assertEqual([], self.parity('<string name="a">50% done, 100%%</string>',
                                         '<string name="a">تم</string>'))


if __name__ == "__main__":
    unittest.main()
