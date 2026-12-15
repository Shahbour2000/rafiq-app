#!/usr/bin/env python3
"""CI workflow policy check (0005 R6, R8). Needs PyYAML (preinstalled on GitHub's ubuntu runners).
Fails on: an action not pinned to a 40-hex commit; no top-level `permissions`; a write permission at the top
level; actions/checkout without persist-credentials: false; any `secrets.` reference (no secrets in CI);
a job without timeout-minutes; no `concurrency`.
Usage: check_workflows.py [repo_root]
"""
import re
import sys
from pathlib import Path

import yaml

PIN = re.compile(r"^[^@\s]+@[0-9a-f]{40}$")


def check_file(path: Path):
    problems = []
    raw = path.read_text(encoding="utf-8")
    doc = yaml.safe_load(raw)
    name = path.name
    if re.search(r"\$\{\{[^}]*\bsecrets\b", raw):
        problems.append(f"{name}: references secrets (no secrets in CI, 0005 R6)")
    perms = doc.get("permissions")
    if perms is None:
        problems.append(f"{name}: no top-level permissions")
    elif perms == "write-all" or (isinstance(perms, dict) and any(v == "write" for v in perms.values())):
        problems.append(f"{name}: top-level write permission")
    if "concurrency" not in doc:
        problems.append(f"{name}: no concurrency group")
    for job_id, job in (doc.get("jobs") or {}).items():
        if "timeout-minutes" not in job:
            problems.append(f"{name}: job {job_id} has no timeout-minutes")
        for step in job.get("steps", []):
            uses = step.get("uses")
            if uses and not uses.startswith("./") and not PIN.match(uses):
                problems.append(f"{name}: unpinned action {uses}")
            if uses and uses.startswith("actions/checkout@") and (step.get("with") or {}).get("persist-credentials") is not False:
                problems.append(f"{name}: checkout without persist-credentials: false")
    return problems


def main(argv):
    root = Path(argv[1]).resolve() if len(argv) > 1 else Path.cwd()
    files = sorted((root / ".github" / "workflows").glob("*.y*ml"))
    problems = []
    if not files:
        problems.append("no workflows found")
    for f in files:
        problems += check_file(f)
    for p in problems:
        print(p)
    print(f"check_workflows: {len(files)} file(s), {len(problems)} problem(s)")
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
