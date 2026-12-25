#!/usr/bin/env python3
"""Guards the rule of docs/DECISIONS/0016: design values live in one file and screens ask the theme.

Why a check and not a habit: a literal colour or "12.dp" in a screen compiles, looks right today, and is found
only when the palette or the type scale changes and one screen does not follow. The dark theme is where it
shows first, and a floating window is where it is easiest to write by hand.

What fails:
- Kotlin or Java under any module's src/main (except core/designsystem): a literal or platform colour, a dp, sp
  or em value however it is built, a text style, weight, font, shape or colour scheme made on the spot, a
  resource lookup that bypasses the theme, or MaterialTheme used directly instead of RafiqTheme.
- a `setContent {` that does not start with RafiqTheme.
- core/designsystem: a literal outside Tokens.kt.
- app resources (XML): a hex colour that is not one of the token values. XML cannot import Kotlin, so the
  launcher icon repeats two tokens; this keeps the copies equal.

What it cannot see: a value computed from plain numbers and handed to a pixel API (a Canvas or a window
manager's pixel size), and anything generated at build time. Comments and string literals are ignored.

Usage: check_design_tokens.py [repo_root]
"""
import re
import sys
from pathlib import Path

DESIGN_SYSTEM = "core/designsystem"
TOKENS_FILE = "Tokens.kt"

# Values that must not be written outside the tokens file.
LITERALS = [
    ("literal colour", r"\bColor\s*\(|\bparseColor\b|\btoColorInt\b|\b0x[Ff]{2}[0-9A-Fa-f]{6}\b"),
    ("named colour", r"\bColor\s*\.\s*(?!Unspecified\b|Transparent\b)[A-Za-z_]\w*"),
    ("dp/sp/em value", r"\.\s*(?:dp|sp|em)\b|\b(?:Dp|TextUnit)\s*\(|\bCOMPLEX_UNIT_\w+|\bsetTextSize\b"),
    ("text style or font made outside the tokens",
     r"\bTextStyle\s*\(|\bFontFamily\b|\bFont\s*\(|\bFontWeight\b|\bR\s*\.\s*font\b|\bTypeface\b"
     r"|\b(?:fontSize|lineHeight|letterSpacing)\s*="),
    ("shape made outside the tokens", r"\b(?:RoundedCornerShape|CutCornerShape)\s*\("),
]

# Extra rules for screens: the theme is the only way in.
SCREEN_ONLY = [
    ("colour scheme or typography built in a screen",
     r"\b(?:lightColorScheme|darkColorScheme|dynamicLightColorScheme|dynamicDarkColorScheme|Typography)\s*\("),
    ("resource lookup that bypasses the theme",
     r"\b(?:colorResource|dimensionResource)\b|\bR\s*\.\s*(?:color|dimen)\b"),
    ("MaterialTheme used directly, ask RafiqTheme", r"\bMaterialTheme\b"),
    ("colour derived in a screen, add a token", r"\.\s*copy\s*\(\s*alpha\b"),
]

COMMENT_OR_STRING = re.compile(
    r'"""[\s\S]*?"""|"(?:\\.|[^"\\\n])*"|\'(?:\\.|[^\'\\\n])+\'|//[^\n]*|/\*[\s\S]*?\*/'
)
SET_CONTENT = re.compile(r"\bsetContent\s*\{\s*(?:\w+\s*->\s*)?(\S{0,11})")
TOKEN_COLOR = re.compile(r"Color\(0xFF([0-9A-Fa-f]{6})\)")
XML_COLOR = re.compile(r"#([0-9A-Fa-f]{8}|[0-9A-Fa-f]{6}|[0-9A-Fa-f]{3,4})(?![0-9A-Za-z])")
XML_COMMENT = re.compile(r"<!--[\s\S]*?-->")


def blank(match: re.Match) -> str:
    """Keeps the line numbers while removing the text."""
    return re.sub(r"[^\n]", " ", match.group(0))


def scan(text: str, rules) -> list:
    found = []
    for name, pattern in rules:
        for m in re.finditer(pattern, text):
            found.append((text.count("\n", 0, m.start()) + 1, name, m.group(0).strip()))
    return sorted(found)


def sources(root: Path):
    for path in sorted(root.rglob("*")):
        if path.suffix not in (".kt", ".java"):
            continue
        rel = path.relative_to(root).as_posix()
        if "/src/main/" in f"/{rel}" and "/build/" not in f"/{rel}":
            yield rel, path


def check(root: Path) -> list:
    problems = []
    tokens = list(root.glob(f"{DESIGN_SYSTEM}/src/main/**/{TOKENS_FILE}"))
    if len(tokens) != 1:
        return [f"expected exactly one {TOKENS_FILE} in {DESIGN_SYSTEM}, found {len(tokens)}"]
    screens = 0
    for rel, path in sources(root):
        code = COMMENT_OR_STRING.sub(blank, path.read_text(encoding="utf-8"))
        if rel.startswith(DESIGN_SYSTEM + "/"):
            if path == tokens[0]:
                continue
            rules = LITERALS
        else:
            screens += 1
            rules = LITERALS + SCREEN_ONLY
            for m in SET_CONTENT.finditer(code):
                if not re.match(r"RafiqTheme\b", m.group(1)):
                    line = code.count("\n", 0, m.start()) + 1
                    problems.append(f"{rel}:{line}: setContent without RafiqTheme")
        problems += [f"{rel}:{line}: {name}: {what}" for line, name, what in scan(code, rules)]
    if not screens:
        problems.append("no screen sources found: the check is looking in the wrong place")

    allowed = {c.upper() for c in TOKEN_COLOR.findall(tokens[0].read_text(encoding="utf-8"))}
    for path in sorted(root.glob("*/src/main/res/**/*.xml")) + sorted(root.glob("*/*/src/main/res/**/*.xml")):
        text = XML_COMMENT.sub(blank, path.read_text(encoding="utf-8"))
        for m in XML_COLOR.finditer(text):
            value = m.group(1).upper()
            if len(value) == 8 and value.startswith("FF"):
                value = value[2:]
            if value not in allowed:
                line = text.count("\n", 0, m.start()) + 1
                problems.append(f"{path.relative_to(root).as_posix()}:{line}: colour #{m.group(1)} is not a token")
    return problems


def main(argv):
    root = Path(argv[1]).resolve() if len(argv) > 1 else Path.cwd()
    problems = check(root)
    for p in problems:
        print(p)
    print(f"check_design_tokens: {len(problems)} problem(s)")
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
