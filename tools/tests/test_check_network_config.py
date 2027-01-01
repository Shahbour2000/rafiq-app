import shutil
import sys
import tempfile
import unittest
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent))
import check_manifest as cm  # noqa: E402

REPO = HERE.parent.parent


class NetworkSecurityConfig(unittest.TestCase):
    def setUp(self):
        self.directory = tempfile.TemporaryDirectory()
        main = Path(self.directory.name) / "main"
        shutil.copytree(REPO / "app" / "src" / "main" / "res" / "xml", main / "res" / "xml")
        shutil.copy(REPO / "app" / "src" / "main" / "res" / "resources.properties", main / "res")
        shutil.copy(REPO / "app" / "src" / "main" / "AndroidManifest.xml", main)
        self.manifest = main / "AndroidManifest.xml"
        self.config = main / "res" / "xml" / "network_security_config.xml"

    def tearDown(self):
        self.directory.cleanup()

    def problems_after(self, path, old, new):
        text = path.read_text(encoding="utf-8")
        self.assertIn(old, text)
        path.write_text(text.replace(old, new, 1), encoding="utf-8")
        return cm.check(self.manifest)

    def test_the_real_one_passes(self):
        self.assertTrue(self.config.exists())
        self.assertEqual([], cm.check(self.manifest))

    def test_a_manifest_that_names_none_fails(self):
        found = self.problems_after(
            self.manifest, 'android:networkSecurityConfig="@xml/network_security_config"', "")
        self.assertEqual(["android:networkSecurityConfig missing"], found)

    def test_a_missing_file_fails(self):
        self.config.unlink()
        self.assertEqual(1, len(cm.check(self.manifest)))

    def test_cleartext_in_the_base_config_fails(self):
        found = self.problems_after(
            self.config, 'cleartextTrafficPermitted="false"', 'cleartextTrafficPermitted="true"')
        self.assertTrue(any("cleartext" in p for p in found), found)

    def test_a_base_config_that_says_nothing_fails(self):
        found = self.problems_after(self.config, ' cleartextTrafficPermitted="false"', "")
        self.assertTrue(any("base-config" in p for p in found), found)

    def test_cleartext_for_one_domain_fails(self):
        found = self.problems_after(
            self.config, "</network-security-config>",
            '<domain-config cleartextTrafficPermitted="true"><domain>example.invalid</domain></domain-config>'
            "</network-security-config>")
        self.assertTrue(any("cleartext" in p for p in found), found)

    def test_certificates_the_user_added_are_not_trusted(self):
        found = self.problems_after(self.config, 'src="system"', 'src="user"')
        self.assertTrue(any("certificates" in p for p in found), found)

    def test_debug_overrides_fail(self):
        found = self.problems_after(
            self.config, "</network-security-config>", "<debug-overrides /></network-security-config>")
        self.assertTrue(any("debug-overrides" in p for p in found), found)


if __name__ == "__main__":
    unittest.main()
