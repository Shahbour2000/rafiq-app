#!/usr/bin/env python3
"""Module boundary check (0005 R9). Reads settings.gradle.kts and each module's build.gradle.kts.
Rules: core:domain depends on no project and on no Android plugin; core:data may use core:domain only;
core:designsystem and shared:contracts depend on no project; app may use any module; nothing depends on app.
Usage: check_modules.py [repo_root]
"""
import re
import sys
from pathlib import Path

ALLOWED = {
    ":app": {":core:domain", ":core:data", ":core:designsystem", ":shared:contracts"},
    ":core:domain": set(),
    ":core:data": {":core:domain"},
    ":core:designsystem": set(),
    ":shared:contracts": set(),
}
ANDROID_PLUGIN = re.compile(r"libs\.plugins\.android\.|com\.android\.")


def modules(root: Path):
    text = (root / "settings.gradle.kts").read_text(encoding="utf-8")
    return re.findall(r'include\(\s*"(:[^"]+)"\s*\)', text)


def check(root: Path):
    problems = []
    declared = modules(root)
    for m in declared:
        if m not in ALLOWED:
            problems.append(f"{m}: module is not in the approved list (0005 R9)")
    for m in ALLOWED:
        if m not in declared:
            problems.append(f"{m}: approved module is missing from settings.gradle.kts")
    for m in declared:
        build = root / m.strip(":").replace(":", "/") / "build.gradle.kts"
        if not build.exists():
            problems.append(f"{m}: build.gradle.kts missing")
            continue
        text = re.sub(r"//.*", "", build.read_text(encoding="utf-8"))
        deps = set(re.findall(r'project\(\s*"(:[^"]+)"\s*\)', text))
        for d in sorted(deps - ALLOWED.get(m, set())):
            problems.append(f"{m} must not depend on {d}")
        if m == ":core:domain" and ANDROID_PLUGIN.search(text):
            problems.append(f"{m} must be pure Kotlin but applies an Android plugin")
        if m == ":shared:contracts" and re.search(r"plugins\s*\{", text):
            problems.append(f"{m} holds documents only but applies a plugin")
    return problems


def main(argv):
    root = Path(argv[1]).resolve() if len(argv) > 1 else Path.cwd()
    problems = check(root)
    for p in problems:
        print(p)
    print(f"check_modules: {len(problems)} problem(s)")
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
