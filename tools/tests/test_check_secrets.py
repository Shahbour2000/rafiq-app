import base64
import json
import sys
import tempfile
import unittest
import zipfile
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent))
import check_secrets as cs  # noqa: E402

# Every fake is put together here, so that the scanner does not find this file.
BODY = "Ab1" * 20
KEY_HEADER = "-----BEGIN " + "PRIVATE KEY-----"
FAKES = {
    "private key": KEY_HEADER + "\n" + BODY + "\n",
    "private key in JSON": '{"private_key": "' + KEY_HEADER + "\\n" + BODY + '"}',
    "AWS access key": "AKIA" + "A1B2" * 4,
    "Google API key": "AIza" + "x" * 35,
    "GitHub token": "ghp_" + "a" * 36,
    "Groq key": "gsk_" + "a" * 52,
    "Supabase secret key": "sb_secret_" + "a" * 31,
    "API secret key": "sk-" + "a" * 48,
}


def jwt(role):
    def part(data):
        return base64.urlsafe_b64encode(json.dumps(data).encode()).decode().rstrip("=")

    return ".".join([part({"alg": "HS256"}), part({"iss": "supabase", "role": role}), "s" * 20])


class Repository(unittest.TestCase):
    def problems(self, path, text=""):
        with tempfile.TemporaryDirectory() as tmp:
            target = Path(tmp) / path
            target.parent.mkdir(parents=True, exist_ok=True)
            target.write_text(text, encoding="utf-8")
            return cs.check(Path(tmp))

    def test_the_repository_passes(self):
        self.assertEqual([], cs.check(HERE.parent.parent))

    def test_each_kind_of_secret_is_found_and_never_printed(self):
        for name, fake in FAKES.items():
            found = self.problems("app/a.txt", "first line\n" + fake)
            self.assertEqual(1, len(found), name)
            self.assertIn("app/a.txt:2: ", found[0])
            self.assertNotIn(fake[-20:], found[0])

    def test_a_service_role_token_is_refused_and_a_public_one_is_not(self):
        self.assertEqual(1, len(self.problems("a.kt", jwt("service_role"))))
        self.assertEqual([], self.problems("a.kt", jwt("anon")))

    def test_a_mention_of_a_pattern_is_not_a_secret(self):
        text = KEY_HEADER + "\n`sb_secret_` and gsk_[A-Za-z0-9]{20,} and task-" + "a" * 40 + "\n"
        self.assertEqual([], self.problems("docs/a.md", text))

    def test_key_stores_and_env_files_are_refused(self):
        for path in ("release.jks", "app/upload.keystore", "a.p12", ".env", "server/.env.local"):
            self.assertEqual(1, len(self.problems(path)), path)

    def test_the_shared_debug_key_and_the_env_example_are_allowed(self):
        for path in ("ci/debug.keystore", ".env.example"):
            self.assertEqual([], self.problems(path), path)


class Apk(unittest.TestCase):
    def problems(self, name, data):
        with tempfile.TemporaryDirectory() as tmp:
            apk = Path(tmp) / "app.apk"
            with zipfile.ZipFile(apk, "w", zipfile.ZIP_DEFLATED) as z:
                z.writestr(name, data)
            return cs.check_apk(apk)

    def test_a_secret_inside_a_compressed_entry_is_found(self):
        found = self.problems("classes.dex", b"\x00\x01" + FAKES["Groq key"].encode() + b"\x00")
        self.assertEqual(["app.apk!classes.dex: Groq key"], found)

    def test_a_key_store_inside_the_apk_is_refused(self):
        self.assertEqual(1, len(self.problems("assets/release.jks", b"")))

    def test_a_clean_apk_passes(self):
        self.assertEqual([], self.problems("classes.dex", b"dex\n035\x00"))


if __name__ == "__main__":
    unittest.main()
