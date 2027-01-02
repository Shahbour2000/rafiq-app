import re
import shutil
import sys
import tempfile
import unittest
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent))
import check_contrast as cc  # noqa: E402
import check_manifest as cm  # noqa: E402
import check_modules as mod  # noqa: E402
import check_workflows as cw  # noqa: E402

REPO = HERE.parent.parent


def copy_repo_parts(dst: Path, parts):
    for p in parts:
        src = REPO / p
        if src.is_dir():
            shutil.copytree(src, dst / p)
        else:
            (dst / p).parent.mkdir(parents=True, exist_ok=True)
            shutil.copy(src, dst / p)


class Modules(unittest.TestCase):
    PARTS = ["settings.gradle.kts", "app/build.gradle.kts", "core/domain/build.gradle.kts", "core/data/build.gradle.kts",
             "core/designsystem/build.gradle.kts", "shared/contracts/build.gradle.kts"]

    def setUp(self):
        self.d = tempfile.TemporaryDirectory()
        self.root = Path(self.d.name)
        copy_repo_parts(self.root, self.PARTS)

    def tearDown(self):
        self.d.cleanup()

    def test_real_layout_passes(self):
        self.assertEqual(mod.check(self.root), [])

    def test_domain_depending_on_data_fails(self):
        f = self.root / "core/domain/build.gradle.kts"
        f.write_text(f.read_text() + '\ndependencies { implementation(project(":core:data")) }\n')
        self.assertTrue(any("must not depend" in p for p in mod.check(self.root)))

    def test_domain_with_android_plugin_fails(self):
        f = self.root / "core/domain/build.gradle.kts"
        f.write_text(f.read_text() + '\nplugins { id("com.android.library") }\n')
        self.assertTrue(any("pure Kotlin" in p for p in mod.check(self.root)))

    def test_extra_module_fails(self):
        f = self.root / "settings.gradle.kts"
        f.write_text(f.read_text() + '\ninclude(":feature:x")\n')
        self.assertTrue(any("not in the approved list" in p for p in mod.check(self.root)))


class Manifest(unittest.TestCase):
    def setUp(self):
        self.d = tempfile.TemporaryDirectory()
        self.root = Path(self.d.name)
        copy_repo_parts(self.root, ["app/src/main/AndroidManifest.xml", "app/src/main/res/xml", "app/src/main/res/resources.properties"])
        self.manifest = self.root / "app/src/main/AndroidManifest.xml"

    def tearDown(self):
        self.d.cleanup()

    def test_real_manifest_passes(self):
        self.assertEqual(cm.check(self.manifest), [])

    def test_backup_enabled_fails(self):
        self.manifest.write_text(self.manifest.read_text().replace('allowBackup="false"', 'allowBackup="true"'))
        self.assertTrue(any("allowBackup" in p for p in cm.check(self.manifest)))

    def test_permission_fails(self):
        self.manifest.write_text(self.manifest.read_text().replace("<application", '<uses-permission android:name="android.permission.INTERNET" />\n<application', 1))
        self.assertTrue(any("permission" in p for p in cm.check(self.manifest)))

    def test_cleartext_fails(self):
        self.manifest.write_text(self.manifest.read_text().replace('usesCleartextTraffic="false"', 'usesCleartextTraffic="true"'))
        self.assertTrue(any("Cleartext" in p for p in cm.check(self.manifest)))

    def test_exported_receiver_fails(self):
        self.manifest.write_text(self.manifest.read_text().replace("</application>", '<receiver android:name=".R" android:exported="true" /></application>'))
        self.assertTrue(any("exported component" in p for p in cm.check(self.manifest)))

    def edit(self, old, new):
        text = self.manifest.read_text()
        self.assertIn(old, text)
        self.manifest.write_text(text.replace(old, new, 1))

    def add_permission(self, name):
        self.edit("<application", f'<uses-permission android:name="{name}" />\n<application')

    def test_the_six_allowed_permissions_are_the_ones_declared(self):
        declared = sorted(re.findall(r'<uses-permission android:name="android\.permission\.(\w+)"', self.manifest.read_text()))
        self.assertEqual(declared, ["FOREGROUND_SERVICE", "FOREGROUND_SERVICE_SPECIAL_USE", "POST_NOTIFICATIONS",
                                    "RECEIVE_BOOT_COMPLETED", "SCHEDULE_EXACT_ALARM", "SYSTEM_ALERT_WINDOW"])

    def test_a_permission_nobody_approved_is_rejected(self):
        self.add_permission("android.permission.USE_EXACT_ALARM")
        self.assertTrue(any("USE_EXACT_ALARM" in p for p in cm.check(self.manifest)))

    def test_sdk23_permission_form_is_rejected_even_for_an_allowed_name(self):
        self.edit("<application", '<uses-permission-sdk-23 android:name="android.permission.FOREGROUND_SERVICE" />\n<application')
        self.assertTrue(any("uses-permission-sdk-23" in p for p in cm.check(self.manifest)))

    def test_tile_service_without_the_system_bind_permission_is_rejected(self):
        self.edit('android:permission="android.permission.BIND_QUICK_SETTINGS_TILE"', "")
        self.assertTrue(any("exported component" in p for p in cm.check(self.manifest)))

    def test_another_exported_service_with_the_bind_permission_is_rejected(self):
        self.edit("</application>", '<service android:name=".Other" android:exported="true" android:permission="android.permission.BIND_QUICK_SETTINGS_TILE" /></application>')
        self.assertTrue(any(".Other" in p for p in cm.check(self.manifest)))

    def test_special_use_service_must_say_why(self):
        self.edit("android.app.PROPERTY_SPECIAL_USE_FGS_SUBTYPE", "something.else")
        self.assertTrue(any("specialUse" in p for p in cm.check(self.manifest)))


class Workflows(unittest.TestCase):
    GOOD = """
name: t
on: push
permissions:
  contents: read
concurrency:
  group: g
jobs:
  a:
    runs-on: ubuntu-24.04
    timeout-minutes: 5
    steps:
      - uses: actions/checkout@3d3c42e5aac5ba805825da76410c181273ba90b1
        with:
          persist-credentials: false
"""

    def run_check(self, text):
        with tempfile.TemporaryDirectory() as d:
            p = Path(d) / "w.yml"
            p.write_text(text)
            return cw.check_file(p)

    def test_good_passes(self):
        self.assertEqual(self.run_check(self.GOOD), [])

    def test_tag_pin_fails(self):
        self.assertTrue(any("unpinned" in p for p in self.run_check(self.GOOD.replace("3d3c42e5aac5ba805825da76410c181273ba90b1", "v4"))))

    def test_missing_persist_fails(self):
        self.assertTrue(any("persist" in p for p in self.run_check(self.GOOD.replace("persist-credentials: false", "fetch-depth: 1"))))

    def test_write_permission_fails(self):
        self.assertTrue(any("write" in p for p in self.run_check(self.GOOD.replace("contents: read", "contents: write"))))

    def test_secrets_fail(self):
        self.assertTrue(any("secrets" in p for p in self.run_check(self.GOOD + "      - run: echo ${{ secrets.X }}\n")))

    def test_word_secrets_in_comment_passes(self):
        self.assertEqual(self.run_check(self.GOOD + "# no secrets. here\n"), [])

    def run_release_check(self, text):
        with tempfile.TemporaryDirectory() as d:
            p = Path(d) / cw.RELEASE_WORKFLOW
            p.write_text(text)
            return cw.check_file(p)

    def test_the_release_workflow_may_read_the_signing_key(self):
        self.assertEqual(self.run_release_check(self.GOOD + "      - run: echo ${{ secrets.RAFIQ }}\n"), [])

    def test_the_release_workflow_must_not_run_on_a_pull_request(self):
        text = self.GOOD.replace("on: push", "on:\n  pull_request:\n  workflow_dispatch:")
        problems = self.run_release_check(text + "      - run: echo ${{ secrets.RAFIQ }}\n")
        self.assertTrue(any("pull request" in p for p in problems))

    def test_no_timeout_fails(self):
        self.assertTrue(any("timeout" in p for p in self.run_check(self.GOOD.replace("    timeout-minutes: 5\n", ""))))

    def test_conflict_markers_fail_with_line_numbers(self):
        # the exact shape committed in 28dc936: empty HEAD side, added line on the other side
        bad = self.GOOD + "<<<<<<< HEAD\n=======\n      - run: echo x\n>>>>>>> dcc78bd (msg)\n"
        problems = self.run_check(bad)
        self.assertEqual(len(problems), 3)
        self.assertTrue(all("merge-conflict marker" in p for p in problems))
        self.assertIn("w.yml:16:", problems[0])

    def test_unparseable_yaml_is_a_problem_not_a_crash(self):
        problems = self.run_check(self.GOOD + "  : [unclosed\n")
        self.assertEqual(len(problems), 1)
        self.assertIn("does not parse", problems[0])

    def test_equals_line_inside_indented_script_is_not_a_marker(self):
        self.assertEqual(self.run_check(self.GOOD + "      - run: |\n          echo\n          =======\n"), [])


class Contrast(unittest.TestCase):
    def test_plan_values_reproduced(self):
        self.assertAlmostEqual(cc.ratio("8A6D3B", "F7F4EE"), 4.42, places=2)  # plan 16 measurement
        self.assertAlmostEqual(cc.ratio("1F2A27", "F7F4EE"), 13.48, places=2)

    def test_real_tokens_pass(self):
        kt = next(REPO.glob("core/designsystem/src/main/kotlin/**/Tokens.kt"))
        problems, _ = cc.check(kt)
        self.assertEqual(problems, [])

    def test_low_contrast_fails(self):
        with tempfile.TemporaryDirectory() as d:
            kt = Path(d) / "Tokens.kt"
            text = next(REPO.glob("core/designsystem/src/main/kotlin/**/Tokens.kt")).read_text()
            kt.write_text(text.replace("0xFF826633", "0xFF8A6D3B"))
            problems, _ = cc.check(kt)
            self.assertTrue(any("LightSecondary" in p for p in problems))


if __name__ == "__main__":
    unittest.main()
