#!/usr/bin/env python3
"""CI workflow policy check (0005 R6, R8). Needs PyYAML (preinstalled on GitHub's ubuntu runners).
Fails on: committed merge-conflict markers or YAML that does not parse (GitHub then starts NO jobs and the run shows
as a 0-second failure named after the file path, see CLAUDE_CHANGELOG 2026-12-18 run 50383112683); an action not pinned to a 40-hex commit; no top-level `permissions`; a write permission at the top
level; actions/checkout without persist-credentials: false; any `secrets.` reference (no secrets in CI);
a job without timeout-minutes; no `concurrency`.

The one exception to the secrets rule is RELEASE_WORKFLOW: the owner's release key reaches CI as repository
secrets (docs/DECISIONS/0059), and that file must not run on a pull request.
Usage: check_workflows.py [repo_root]
"""
import re
import sys
from pathlib import Path

import yaml

PIN = re.compile(r"^[^@\s]+@[0-9a-f]{40}$")
CONFLICT = re.compile(r"^(<{7}( |$)|={7}$|>{7}( |$))", re.MULTILINE)
SECRETS = re.compile(r"\$\{\{[^}]*\bsecrets\b")
PULL_REQUEST = re.compile(r"^\s*pull_request(_target)?\s*:", re.MULTILINE)
# The only workflow that may read repository secrets, and the only one that must never run on a pull request
# (docs/DECISIONS/0059: the owner's release key is a repository secret).
RELEASE_WORKFLOW = "release.yml"


def check_file(path: Path):
    problems = []
    raw = path.read_text(encoding="utf-8")
    name = path.name
    for m in CONFLICT.finditer(raw):
        line = raw.count("\n", 0, m.start()) + 1
        problems.append(f"{name}:{line}: merge-conflict marker (GitHub rejects the file and starts no jobs)")
    if problems:
        return problems
    try:
        doc = yaml.safe_load(raw)
    except yaml.YAMLError as e:
        return [f"{name}: YAML does not parse: {str(e).splitlines()[0]}"]
    if not isinstance(doc, dict):
        return [f"{name}: not a YAML mapping"]
    if SECRETS.search(raw) and name != RELEASE_WORKFLOW:
        problems.append(f"{name}: references secrets (no secrets in CI, 0005 R6; only {RELEASE_WORKFLOW} may, 0059)")
    if name == RELEASE_WORKFLOW and PULL_REQUEST.search(raw):
        problems.append(f"{name}: a workflow that reads secrets must not run on pull requests")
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
