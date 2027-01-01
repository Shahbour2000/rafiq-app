import contextlib
import io
import os
import sys
import tempfile
import unittest
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent))
import check_manifest as cm  # noqa: E402

OWN = "com.rafiq.app.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"


def dump(*names, kind="uses-permission"):
    lines = ["package: com.rafiq.app", "permission: " + OWN]
    return "\n".join(lines + [f"{kind}: name='{name}'" for name in names]) + "\n"


class Dump(unittest.TestCase):
    def test_the_allowlist_and_the_app_s_own_receiver_permission_pass(self):
        self.assertEqual([], cm.apk_problems(dump(OWN, *sorted(cm.ALLOWED_PERMISSIONS))))

    def test_a_permission_a_library_merged_in_is_a_problem(self):
        self.assertEqual(
            ["permission not in the allowlist: android.permission.INTERNET"],
            cm.apk_problems(dump("android.permission.INTERNET")),
        )

    def test_the_sdk_23_form_is_a_problem_even_for_an_allowed_name(self):
        found = cm.apk_problems(dump("android.permission.POST_NOTIFICATIONS", kind="uses-permission-sdk-23"))
        self.assertEqual(1, len(found))

    def test_an_empty_dump_does_not_pass(self):
        self.assertEqual(["the dump names no package: nothing was checked"], cm.apk_problems(""))


@unittest.skipIf(os.name == "nt", "the stand-in for aapt2 is a shell script")
class Command(unittest.TestCase):
    def run_with(self, body, apks=("a.apk",)):
        with tempfile.TemporaryDirectory() as tmp:
            tool = Path(tmp) / "aapt2"
            tool.write_text("#!/bin/sh\n" + body, encoding="utf-8")
            tool.chmod(0o755)
            out = io.StringIO()
            with contextlib.redirect_stdout(out):
                code = cm.main(["check_manifest.py", "--apk", str(tool), *apks])
            return code, out.getvalue()

    def test_a_clean_apk_passes(self):
        code, out = self.run_with("echo 'package: com.rafiq.app'\n")
        self.assertEqual(0, code, out)

    def test_an_extra_permission_fails_and_names_the_apk(self):
        code, out = self.run_with(
            "echo 'package: com.rafiq.app'\necho \"uses-permission: name='android.permission.CAMERA'\"\n"
        )
        self.assertEqual(1, code)
        self.assertIn("a.apk: permission not in the allowlist: android.permission.CAMERA", out)

    def test_a_tool_that_fails_does_not_pass(self):
        code, _ = self.run_with("exit 1\n")
        self.assertEqual(1, code)

    def test_no_apk_is_an_error(self):
        code, _ = self.run_with("echo 'package: com.rafiq.app'\n", apks=())
        self.assertEqual(2, code)


if __name__ == "__main__":
    unittest.main()
