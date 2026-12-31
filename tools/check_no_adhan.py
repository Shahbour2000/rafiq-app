#!/usr/bin/env python3
"""No adhan in the build (plan 18, acceptance 5): no audio file, nothing that plays sound, and no notification
code in a prayer package. Reads every source set of every module except the tests. See docs/DECISIONS/0038.
Usage: check_no_adhan.py [repo_root]
"""
import re
import sys
from pathlib import Path

from check_modules import modules

AUDIO = {".aac", ".amr", ".flac", ".m4a", ".mid", ".midi", ".mp3", ".oga", ".ogg", ".opus", ".wav"}
CODE = {".java", ".kt", ".xml"}
TEST_SETS = {"androidTest", "test"}
SOUND = re.compile(r"\b(AudioTrack|ExoPlayer|MediaPlayer|Ringtone|RingtoneManager|SoundPool|ToneGenerator|setSound)\b"

                   r"|androidx\.media3")
NOTIFY = re.compile(r"\b(AlarmManager|Notification|NotificationChannel|NotificationCompat|NotificationManager)\b")
COMMENT = re.compile(r"/\*.*?\*/|<!--.*?-->|(?<!:)//[^\n]*", re.S)


def code_of(path: Path):
    return COMMENT.sub("", path.read_text(encoding="utf-8"))


def check(root: Path):
    problems = []
    builds = [root / "gradle" / "libs.versions.toml"]
    for module in modules(root):
        home = root / module.strip(":").replace(":", "/")
        builds.append(home / "build.gradle.kts")
        for path in sorted(home.glob("src/*/**/*")):
            if not path.is_file() or path.relative_to(home / "src").parts[0] in TEST_SETS:
                continue
            name = path.relative_to(root).as_posix()
            suffix = path.suffix.lower()
            if suffix in AUDIO:
                problems.append(f"{name}: audio file")
            if suffix not in CODE:
                continue
            code = code_of(path)
            found = SOUND.search(code)
            if found:
                problems.append(f"{name}: plays sound ({found.group(0)})")
            found = NOTIFY.search(code)
            if found and "prayer" in path.relative_to(home).parts:
                problems.append(f"{name}: notification code in a prayer package ({found.group(0)})")
    for build in builds:

        if build.is_file() and "media3" in re.sub(r"(//|#)[^\n]*", "", build.read_text(encoding="utf-8")):
            problems.append(f"{build.relative_to(root).as_posix()}: media playback dependency")
    return problems


def main(argv):
    root = Path(argv[1]).resolve() if len(argv) > 1 else Path.cwd()
    problems = check(root)
    for p in problems:
        print(p)
    print(f"check_no_adhan: {len(problems)} problem(s)")
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
