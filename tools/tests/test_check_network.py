import sys
import tempfile
import unittest
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent))
import check_network as cn  # noqa: E402

# Put together here, so that no other check reads these as real addresses.
SECURE = "https" + "://"
PLAIN = "http" + "://"
ANDROID = PLAIN + "schemas.android.com/apk/res/android"


def problems(files):
    with tempfile.TemporaryDirectory() as tmp:
        for path, text in files.items():
            target = Path(tmp) / path
            target.parent.mkdir(parents=True, exist_ok=True)
            target.write_text(text, encoding="utf-8")
        return cn.check(Path(tmp))


class Addresses(unittest.TestCase):
    KOTLIN = "app/src/main/java/com/rafiq/app/A.kt"

    def test_an_address_in_a_string_is_a_problem(self):
        found = problems({self.KOTLIN: 'val a = 1\nval url = "' + SECURE + 'example.invalid/x"\n'})
        self.assertEqual([self.KOTLIN + ":2: address of a host that is not allowed: example.invalid"], found)

    def test_a_plain_address_is_a_problem(self):
        found = problems({"core/data/src/main/kotlin/B.kt": 'val u = "' + PLAIN + 'example.invalid"\n'})
        self.assertEqual(1, len(found))
        self.assertIn("cleartext address", found[0])

    def test_an_address_in_a_resource_is_a_problem(self):
        xml = '<resources><string name="a">' + SECURE + "example.invalid</string></resources>\n"
        self.assertEqual(1, len(problems({"app/src/main/res/values/strings.xml": xml})))

    def test_namespaces_comments_and_patterns_are_not_addresses(self):
        self.assertEqual([], problems({
            "app/src/main/AndroidManifest.xml":
                '<manifest xmlns:android="' + ANDROID + '">\n<!-- ' + SECURE + "example.invalid -->\n</manifest>\n",
            self.KOTLIN: "// See " + SECURE + 'example.invalid\nval r = Regex("""' + SECURE + '[^ ]*""")\n',
        }))

    def test_test_code_is_not_the_app(self):
        self.assertEqual([], problems({"app/src/test/java/T.kt": 'val u = "' + PLAIN + 'example.invalid"\n'}))


class Libraries(unittest.TestCase):
    def test_a_crash_reporting_library_in_the_catalog_is_a_problem(self):
        line = 'x = { module = "com.google.firebase:firebase-crashlytics" }\n'
        found = problems({"gradle/libs.versions.toml": "[libraries]\n" + line})
        self.assertEqual(["gradle/libs.versions.toml:2: crash reporting or analytics library: crashlytics"], found)

    def test_one_written_into_a_build_file_is_a_problem(self):
        found = problems({"app/build.gradle.kts": 'implementation("io.sentry:sentry-android:1.0")\n'})
        self.assertEqual(1, len(found))

    def test_a_comment_naming_one_is_not(self):
        self.assertEqual([], problems({
            "gradle/libs.versions.toml": "# no crashlytics here\n",
            "app/build.gradle.kts": "// not io.sentry either\n",
        }))


class ThisRepository(unittest.TestCase):
    def test_it_passes(self):
        self.assertEqual([], cn.check(HERE.parent.parent))


if __name__ == "__main__":
    unittest.main()
