#!/usr/bin/env python3
"""Turns a failed Gradle log into GitHub error annotations, so a failure is visible on the run page and through
the public check-run annotations without downloading logs.

1. The whole "* What went wrong:" block (up to BLOCK_LINES lines, ended by "* Try:") is one annotation. Gradle
   puts the root cause there as nested "Caused by:" / "> Could not ..." lines (CI run 1 of Stage 2 lost it
   because only the first matching lines were kept).
2. A few single-line pattern hits (compiler errors, failed tasks) follow, up to LIMIT annotations in total.
Usage: ci_annotate.py <logfile> [title]
"""
import re
import sys
from pathlib import Path

BLOCK_LINES = 40
BLOCK_CHARS = 3500
LIMIT = 10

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


def what_went_wrong(lines):
    """Returns the 'What went wrong' block(s) as strings (one per block), empty list if none."""
    blocks = []
    i = 0
    while i < len(lines):
        if lines[i].startswith("* What went wrong"):
            block = []
            j = i + 1
            while j < len(lines) and len(block) < BLOCK_LINES and not lines[j].startswith("* Try"):
                if lines[j].strip():
                    block.append(lines[j].rstrip())
                j += 1
            blocks.append("\n".join(block)[:BLOCK_CHARS])
            i = j
        else:
            i += 1
    return blocks


def pick(lines, limit=LIMIT):
    chosen = list(what_went_wrong(lines))[:3]
    limit = max(limit, len(chosen))
    for i, line in enumerate(lines):
        if any(p.search(line) for p in PATTERNS):
            text = line.strip()[:300]
            if text and text not in chosen and not any(text in c for c in chosen):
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
