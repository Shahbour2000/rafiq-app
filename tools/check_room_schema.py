#!/usr/bin/env python3
"""The exported Room schema after a build (plan 25, docs/DECISIONS/0052). A committed version that the build
changed is a problem: a database in use has that shape. A version not committed yet is noted. Needs git.
Usage: check_room_schema.py [repo_root]
"""
import subprocess
import sys
from pathlib import Path

SCHEMAS = "core/data/schemas"


def check(root: Path):
    """(problems, notes) for the schema files the build left in [root]."""
    # -z: names come unquoted; --no-renames: one name for each entry.
    status = subprocess.run(
        ["git", "status", "--porcelain", "-z", "--no-renames", "--untracked-files=all", "--", SCHEMAS],
        cwd=root, capture_output=True, check=True).stdout.decode()
    if not any((root / SCHEMAS).rglob("*.json")) and not status:
        return [f"{SCHEMAS}: the build wrote no schema"], []
    problems, notes = [], []
    for entry in filter(None, status.split("\0")):
        state, name = entry[:2], entry[3:]
        if state == "??" or state[0] == "A":
            notes.append(f"{name}: not committed yet; take it from the room-schema artifact of this run")
        else:
            problems.append(f"{name}: a committed schema changed; a new shape needs a new version and a migration")
    return problems, notes


def main(argv):
    root = Path(argv[1]).resolve() if len(argv) > 1 else Path.cwd()
    problems, notes = check(root)
    for note in notes:
        # Shown on the run page by GitHub.
        print(f"::warning title=Room schema::{note}")
    for problem in problems:
        print(problem)
    print(f"check_room_schema: {len(problems)} problem(s)")
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
