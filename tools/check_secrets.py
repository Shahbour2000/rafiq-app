#!/usr/bin/env python3
"""No secret in the repository or in the APK (plan 15, 25). Looks for the shapes of the keys this project could
meet, for key stores and for .env files. Never prints what it found. See docs/DECISIONS/0050.
Usage: check_secrets.py [repo_root]
       check_secrets.py --apk app.apk...
"""
import base64
import re
import subprocess
import sys
import zipfile
from pathlib import Path

PATTERNS = {
    # The header alone is how documents mention a key; a key has its text after it.
    "private key": re.compile(rb"-----BEGIN (?:[A-Z]+ )*PRIVATE KEY(?: BLOCK)?-----(?:\\n|\\r|\s)+"
                              rb"(?:[A-Za-z-]+: [^\n]*\n\s*)*[A-Za-z0-9+/]{40}"),
    "AWS access key": re.compile(rb"(?<![A-Z0-9])AKIA[0-9A-Z]{16}(?![A-Z0-9])"),
    "Google API key": re.compile(rb"AIza[0-9A-Za-z_-]{35}"),
    "GitHub token": re.compile(rb"gh[pousr]_[A-Za-z0-9]{36}|github_pat_[A-Za-z0-9_]{50}"),
    "Groq key": re.compile(rb"gsk_[A-Za-z0-9]{40}"),
    "Supabase secret key": re.compile(rb"sb_secret_[A-Za-z0-9_-]{20}|sbp_[a-f0-9]{40}"),
    "API secret key": re.compile(rb"(?<![A-Za-z0-9_-])sk-(?:proj-|ant-)?[A-Za-z0-9_-]{32}"),
}
TOKEN = re.compile(rb"eyJ[A-Za-z0-9_-]{8,}\.(eyJ[A-Za-z0-9_-]{8,})\.[A-Za-z0-9_-]{8,}")
KEY_FILES = {".jks", ".keystore", ".p12", ".pfx"}
# The debug key every build shares, on purpose (docs/DECISIONS/0018).
ALLOWED_FILES = {"ci/debug.keystore", ".env.example"}
SKIPPED_DIRS = {".git", ".gradle", "build", "__pycache__"}


def forbidden_file(name: str):
    if name in ALLOWED_FILES:
        return None
    base = name.rsplit("/", 1)[-1]
    if Path(base).suffix.lower() in KEY_FILES:
        return "key store"
    if base != ".env.example" and (base == ".env" or base.startswith(".env.")):
        return "environment file"
    return None


def is_service_role(payload: bytes):
    try:
        text = base64.urlsafe_b64decode(payload + b"=" * (-len(payload) % 4))
    except ValueError:
        return False
    return b"service_role" in text


def secrets_in(data: bytes):
    """(offset, kind) for each secret in [data]."""
    for kind, pattern in PATTERNS.items():
        for found in pattern.finditer(data):
            yield found.start(), kind
    for found in TOKEN.finditer(data):
        if is_service_role(found.group(1)):
            yield found.start(), "Supabase service role token"


def files(root: Path):
    """What git would commit; outside a repository, everything but build outputs."""
    if (root / ".git").exists():
        listed = subprocess.run(["git", "ls-files", "-z", "--cached", "--others", "--exclude-standard"],
                                cwd=root, capture_output=True, check=True).stdout
        return sorted(name for name in listed.decode().split("\0") if name and (root / name).is_file())
    return sorted(path.relative_to(root).as_posix() for path in root.rglob("*")
                  if path.is_file() and not SKIPPED_DIRS.intersection(path.relative_to(root).parts))


def check(root: Path):
    problems = []
    for name in files(root):
        forbidden = forbidden_file(name)
        if forbidden:
            problems.append(f"{name}: {forbidden}")
        data = (root / name).read_bytes()
        for offset, kind in secrets_in(data):
            line = data.count(b"\n", 0, offset) + 1
            problems.append(f"{name}:{line}: {kind}")
    return problems


def check_apk(apk: Path):
    problems = []
    with zipfile.ZipFile(apk) as archive:
        for name in archive.namelist():
            forbidden = forbidden_file(name)
            if forbidden:
                problems.append(f"{apk.name}!{name}: {forbidden}")
            problems += [f"{apk.name}!{name}: {kind}" for _, kind in secrets_in(archive.read(name))]
    return problems


def main(argv):
    if argv[1:2] == ["--apk"]:
        apks = [Path(a) for a in argv[2:]]
        if not apks:
            print("check_secrets: no APK given")
            return 2
        problems = [p for apk in apks for p in check_apk(apk)]
    else:
        problems = check(Path(argv[1]).resolve() if len(argv) > 1 else Path.cwd())
    for p in problems:
        print(p)
    print(f"check_secrets: {len(problems)} problem(s)")
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
