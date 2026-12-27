#!/usr/bin/env python3
"""String check (docs/DECISIONS/0005 R10; acceptance T-0.2). No external dependencies.

1. Hard-coded UI text, in the UI modules' Kotlin sources. A string literal containing a letter fails when
   - its file declares a @Composable, wherever the literal sits (a branch, a variable, our own composable), or
   - in any file, it is handed to something the user sees: a Compose text function, a text-like argument or
     assignment (contentDescription =, tile.label =, ...), a notification, a toast, a snackbar.
   Never flagged: annotation arguments, Log.* and testTag(...) arguments, == / != operands, `when` branch labels,
   and literals with no words of their own ("$count", "%", digits).
2. Resource parity: every translatable string/plural in res/values must exist in each res/values-<lang>
   folder and the reverse.

Limits: a text scanner, not a Kotlin parser. In a file without a @Composable it does not follow a literal held
in a variable first, or one inside an `if { }` block body. XML and the manifest are not scanned.
What is left over (identifiers in screen files) is listed in tools/check_strings_allowlist.txt as
`relative/path.kt|exact literal`; an entry covers that literal everywhere in that file.
Usage: check_strings.py [repo_root]
"""
import re
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

UI_SOURCE_DIRS = ["app/src/main", "core/designsystem/src/main"]
RES_DIRS = ["app/src/main/res"]
COMPOSABLE = re.compile(r"@Composable\b")
SINK_CALLS = {
    "Text", "BasicText", "TextButton", "OutlinedTextField", "TextField", "makeText", "showSnackbar",
    "setContentTitle", "setContentText", "setSubText", "setTicker", "setTitle", "setText",
    "NotificationChannel", "Action.Builder",
}
SINK_NAMES = {
    "text", "contentDescription", "label", "placeholder", "title", "subtitle", "supportingText", "hint",
    "stateDescription",
}
CALLEE = re.compile(r"(@?)([\w.:]+)\s*$")
ASSIGNED = re.compile(r"\b(\w+)\s*=(?!=)[ \t]*(?:\n\s*)?[^=\n]*$")


def lex(src: str):
    """Splits Kotlin source into (code, literals). `code` is the source with comments and literal contents
    blanked, same length and same line breaks. `literals` holds (start, end, words): the text of each string
    literal with its ${...} and $name templates removed. Literals inside a template are listed too."""
    code, literals, n = list(src), [], len(src)

    def blank(i, j):
        for k in range(i, min(j, n)):
            if code[k] != "\n":
                code[k] = " "

    def string(i):
        quote = '"""' if src.startswith('"""', i) else '"'
        j, words = i + len(quote), []
        while j < n and not src.startswith(quote, j):
            if src.startswith("${", j):
                blank(j, j + 2)
                end = block(j + 2)
                blank(end - 1, end)
                j = end
                words.append(" ")
                continue
            name = re.compile(r"\$[A-Za-z_]\w*").match(src, j)
            escape = re.compile(r"\\u([0-9a-fA-F]{4})|\\.").match(src, j) if quote == '"' else None
            token = name or escape
            if token:
                words.append(chr(int(escape.group(1), 16)) if escape and escape.group(1) else " ")
                blank(j, token.end())
                j = token.end()
            else:
                words.append(src[j])
                blank(j, j + 1)
                j += 1
        end = min(j + len(quote), n)
        literals.append((i, end, "".join(words)))
        return end

    def block(i):
        """Reads code from i; returns the index after the unmatched } that ends a template, or the end."""
        depth = 0
        while i < n:
            if src[i] == '"':
                i = string(i)
            elif src[i] == "'":
                j = i + 1
                while j < n and src[j] != "'":
                    j += 2 if src[j] == "\\" else 1
                blank(i + 1, j)
                i = j + 1
            elif src.startswith("//", i):
                j = src.find("\n", i)
                j = n if j == -1 else j
                blank(i, j)
                i = j
            elif src.startswith("/*", i):
                j = src.find("*/", i + 2)
                j = n if j == -1 else j + 2
                blank(i, j)
                i = j
            elif src[i] == "}" and depth == 0:
                return i + 1
            else:
                depth += {"{": 1, "}": -1}.get(src[i], 0)
                i += 1
        return n

    i = 0
    while i < n:
        i = block(i)
    return "".join(code), literals


def context(code: str, start: int):
    """(callee, is_annotation, assigned_name) for the expression that begins at `start`."""
    depth, braces, comma, i = 0, 0, None, start - 1
    while i >= 0:
        c = code[i]
        if c in ")]":
            depth += 1
        elif c == "}":
            braces += 1
        elif c == "{":
            if braces == 0:
                break
            braces -= 1
        elif c in "([":
            if depth == 0:
                break
            depth -= 1
        elif c == "," and depth == 0 and braces == 0 and comma is None:
            comma = i
        i -= 1
    callee = CALLEE.search(code, 0, i) if i >= 0 and code[i] == "(" else None
    segment = code[(comma if comma is not None else i) + 1 : start]
    assigned = ASSIGNED.search(segment)
    return (
        callee.group(2) if callee else "",
        bool(callee and callee.group(1)),
        assigned.group(1) if assigned else "",
    )


def is_sink(callee: str, name: str) -> bool:
    parts = callee.split(".")
    return name in SINK_NAMES or parts[-1] in SINK_CALLS or ".".join(parts[-2:]) in SINK_CALLS


def never_shown(code: str, start: int, end: int, callee: str, annotation: bool) -> bool:
    before, after = code[max(0, start - 80) : start].rstrip(), code[end : end + 80].lstrip()
    return (
        annotation
        or callee.startswith("Log.")
        or callee.split(".")[-1] == "testTag"
        or before.endswith(("==", "!="))
        or after.startswith(("==", "!=", "->"))
    )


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
            src = kt.read_text(encoding="utf-8")
            code, literals = lex(src)
            screen = bool(COMPOSABLE.search(code))
            for start, end, words in literals:
                if not any(c.isalpha() for c in words):
                    continue
                callee, annotation, name = context(code, start)
                if never_shown(code, start, end, callee, annotation):
                    continue
                if not (screen or is_sink(callee, name)):
                    continue
                quote = 3 if src.startswith('"""', start) else 1
                literal = src[start + quote : end - quote]
                if f"{rel}|{literal}" in allow:
                    continue
                line = src.count("\n", 0, start) + 1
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
