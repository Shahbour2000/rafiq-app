#!/usr/bin/env python3
"""Turns the most useful lines of a failed Gradle log into GitHub error annotations (max 10), so a failure is
visible on the run page and through the public check-run annotations without downloading logs.
Usage: ci_annotate.py <logfile> [title]
"""
import re
import sys
from pathlib import Path

PATTERNS = [
    re.compile(r"^e: "),
    re.compile(r"^.*\.kt:\d+:\d+ "),
    re.compile(r"^> Task .* FAILED"),
    re.compile(r"^\* What went wrong"),
    re.compile(r"^Execution failed for task"),
    re.compile(r"^FAILURE: "),
    re.compile(r"^.*(AAR metadata|Could not resolve|Could not find|Resolution of the configuration)"),
    re.compile(r"^.*(FAILED|AssertionError|Test.*failed|INSTRUMENTATION_FAILED)"),
    re.compile(r"^\s*> .+"),
]


def escape(s: str) -> str:
    return s.replace("%", "%25").replace("\r", "%0D").replace("\n", "%0A")


def pick(lines, limit=10):
    chosen = []
    for i, line in enumerate(lines):
        if any(p.search(line) for p in PATTERNS):
            text = line.strip()[:300]
            if text and text not in chosen:
                chosen.append(text)
        if len(chosen) >= limit:
            break
    return chosen


def main(argv):
    path = Path(argv[1])
    title = argv[2] if len(argv) > 2 else "Gradle failure"
    if not path.exists():
        print(f"::error title={escape(title)}::log file {path} not found")
        return 0
    for text in pick(path.read_text(encoding="utf-8", errors="replace").splitlines()):
        print(f"::error title={escape(title)}::{escape(text)}")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
