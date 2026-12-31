import sys
import tempfile
import unittest
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent))
import check_no_adhan as na  # noqa: E402



class NoAdhan(unittest.TestCase):
    def problems(self, path, text=""):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            (root / "settings.gradle.kts").write_text('include(":app")\n', encoding="utf-8")
            target = root / path
            target.parent.mkdir(parents=True, exist_ok=True)
            target.write_text(text, encoding="utf-8")
            return na.check(root)

    def test_the_repository_passes(self):
        self.assertEqual([], na.check(HERE.parent.parent))

    def test_an_audio_file_is_refused_in_any_shipped_source_set(self):
        for path in ("app/src/main/res/raw/call.mp3", "app/src/debug/assets/call.OGG"):
            self.assertEqual(1, len(self.problems(path)), path)

    def test_playing_sound_is_refused(self):
        self.assertEqual(1, len(self.problems("app/src/main/java/A.kt", "val p = MediaPlayer()\n")))

    def test_notification_code_in_a_prayer_package_is_refused(self):
        code = "fun f(m: NotificationManager) = m\n"
        self.assertEqual(1, len(self.problems("app/src/main/java/x/prayer/A.kt", code)))
        self.assertEqual([], self.problems("app/src/main/java/x/reminder/A.kt", code))

    def test_comments_and_tests_do_not_count(self):
        self.assertEqual([], self.problems("app/src/main/java/A.kt", "// no MediaPlayer here\n/* setSound */\n"))
        self.assertEqual([], self.problems("app/src/test/java/A.kt", "val p = MediaPlayer()\n"))

    def test_a_media_dependency_is_refused(self):
        line = 'implementation("androidx.media3:media3-exoplayer:1.0.0")\n'
        self.assertEqual(1, len(self.problems("app/build.gradle.kts", line)))



if __name__ == "__main__":
    unittest.main()
