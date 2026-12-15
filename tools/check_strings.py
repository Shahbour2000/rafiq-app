#!/usr/bin/env python3
"""String check (docs/DECISIONS/0005 R10; acceptance T-0.2). No external dependencies.

1. Hard-coded UI text: fails on a string literal containing a letter that is passed to a UI text function
   (Text(...), text =, contentDescription =, label =, ...) in the UI modules' Kotlin sources.
2. Resource parity: every translatable string/plural in res/values must exist in each res/values-<lang>
   folder and the reverse.

Limits: a text scanner, not a Kotlin parser. It does not follow a literal assigned to a variable first.
False positives are listed in tools/check_strings_allowlist.txt as `relative/path.kt|exact literal`.
Usage: check_strings.py [repo_root]
"""
import re
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

UI_SOURCE_DIRS = ["app/src/main", "core/designsystem/src/main"]
RES_DIRS = ["app/src/main/res"]
LETTER = re.compile(r"[A-Za-z؀-ۿ]")
CALL = re.compile(r'\b(?:Text|BasicText|TextButton|OutlinedTextField|TextField)\s*\(\s*(?:text\s*=\s*)?"((?:[^"\\]|\\.)*)"')
NAMED = re.compile(
    r'\b(?:text|contentDescription|label|placeholder|title|subtitle|supportingText|hint|stateDescription)\s*=\s*"((?:[^"\\]|\\.)*)"'
)
TOAST = re.compile(r'\bToast\.makeText\([^)]*?,\s*"((?:[^"\\]|\\.)*)"')


def strip_comments(src: str) -> str:
    """Removes // and /* */ comments while keeping string literals and line numbers intact."""
    out, i, n = [], 0, len(src)
    while i < n:
        c = src[i]
        if src.startswith('"""', i):
            j = src.find('"""', i + 3)
            j = n if j == -1 else j + 3
            out.append(src[i:j])
            i = j
        elif c == '"':
            j = i + 1
            while j < n and src[j] != '"':
                j += 2 if src[j] == "\\" else 1
            out.append(src[i : j + 1])
            i = j + 1
        elif c == "'":
            j = i + 1
            while j < n and src[j] != "'":
                j += 2 if src[j] == "\\" else 1
            out.append(src[i : j + 1])
            i = j + 1
        elif src.startswith("//", i):
            j = src.find("\n", i)
            i = n if j == -1 else j
        elif src.startswith("/*", i):
            j = src.find("*/", i + 2)
            j = n if j == -1 else j + 2
            out.append("".join("\n" if ch == "\n" else " " for ch in src[i:j]))
            i = j
        else:
            out.append(c)
            i += 1
    return "".join(out)


def load_allowlist(path: Path):
    entries = set()
    if path.exists():
        for line in path.read_text(encoding="utf-8").splitlines():
            line = line.strip()
            if line and not line.startswith("#"):
                entries.add(line)
    return entries


def scan_kotlin(root: Path, allow):
    problems = []
    for rel_dir in UI_SOURCE_DIRS:
        base = root / rel_dir
        if not base.exists():
            continue
        for kt in sorted(base.rglob("*.kt")):
            rel = kt.relative_to(root).as_posix()
            text = strip_comments(kt.read_text(encoding="utf-8"))
            for regex in (CALL, NAMED, TOAST):
                for m in regex.finditer(text):
                    literal = m.group(1)
                    if not LETTER.search(literal):
                        continue
                    if f"{rel}|{literal}" in allow:
                        continue
                    line = text.count("\n", 0, m.start()) + 1
                    problems.append(f'{rel}:{line}: hard-coded UI text "{literal}"')
    return sorted(set(problems))


def _names(xml_path: Path):
    tree = ET.parse(xml_path)
    result = {}
    for el in tree.getroot():
        if el.tag in ("string", "plurals", "string-array") and el.get("name"):
            result[el.get("name")] = el.get("translatable") != "false"
    return result


def check_parity(res_dir: Path):
    problems = []
    base = res_dir / "values"
    if not base.exists():
        return [f"{res_dir}: missing values folder"]
    default = {}
    for f in sorted(base.glob("*.xml")):
        default.update(_names(f))
    translatable = {k for k, t in default.items() if t}
    for loc in sorted(res_dir.glob("values-*")):
        if not re.fullmatch(r"values-[a-z]{2,3}(-r[A-Z]{2})?", loc.name):
            continue
        found = {}
        for f in sorted(loc.glob("*.xml")):
            found.update(_names(f))
        for k in sorted(translatable - set(found)):
            problems.append(f"{loc.name}: missing translation of '{k}'")
        for k in sorted(set(found) - set(default)):
            problems.append(f"{loc.name}: '{k}' has no default in values")
    return problems


def main(argv):
    root = Path(argv[1]).resolve() if len(argv) > 1 else Path.cwd()
    allow = load_allowlist(root / "tools" / "check_strings_allowlist.txt")
    problems = scan_kotlin(root, allow)
    for rel in RES_DIRS:
        if (root / rel).exists():
            problems += check_parity(root / rel)
    for p in problems:
        print(p)
    print(f"check_strings: {len(problems)} problem(s)")
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
