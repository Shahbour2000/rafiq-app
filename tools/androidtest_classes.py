#!/usr/bin/env python3
"""Lists the instrumented test classes to run under Gradle, positively.

The emulator script used to run every class and exclude two by name (`notClass`). That is a negative gate: if the
exclusion is not delivered - a runner-argument quirk, a task that resolves the property differently - the excluded
class runs anyway, and a class that expects an `-e` argument fails on a missing one instead of skipping. This lists
what should run, so the exclusion cannot be lost silently, and it fails loudly if a test class would be left out.

A class counts as a test class when its file declares `@Test`. Support files (no @Test) are not listed.

Usage: androidtest_classes.py <repo-root> [--exclude FQCN]...
Prints a comma-separated list on one line, sorted. Exit 2 when the list is empty.
"""
import re
import sys
from pathlib import Path

SRC = Path("app/src/androidTest")
PACKAGE = re.compile(r"^\s*package\s+([\w.]+)", re.M)
CLASS = re.compile(r"^\s*(?:open\s+|internal\s+|abstract\s+)?class\s+(\w+)", re.M)


def test_classes(root: Path):
    found = []
    base = root / SRC
    if not base.exists():
        return found
    for kt in sorted(base.rglob("*.kt")):
        text = kt.read_text(encoding="utf-8")
        if "@Test" not in text:
            continue
        pkg = PACKAGE.search(text)
        if not pkg:
            continue
        for name in CLASS.findall(text):
            found.append(f"{pkg.group(1)}.{name}")
    return sorted(set(found))


def main(argv):
    if len(argv) < 2:
        print(__doc__)
        return 64
    root = Path(argv[1]).resolve()
    exclude = set()
    args = argv[2:]
    i = 0
    while i < len(args):
        if args[i] == "--exclude" and i + 1 < len(args):
            exclude.add(args[i + 1])
            i += 2
        else:
            print(f"unknown argument: {args[i]}")
            return 64
    classes = [c for c in test_classes(root) if c not in exclude]
    if not classes:
        print("no instrumented test classes to run", file=sys.stderr)
        return 2
    print(",".join(classes))
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
