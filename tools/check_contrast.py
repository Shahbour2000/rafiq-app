#!/usr/bin/env python3
"""WCAG contrast check of the design tokens (plan section 16). Reads core/designsystem/.../Tokens.kt.
Text pairs must reach 4.5:1 on background and on surface (AA, normal text); error text and primary
(as text) too. Usage: check_contrast.py [repo_root]
"""
import re
import sys
from pathlib import Path

COLOR_LINE = re.compile(r"^(?:internal )?val (\w+) = Color\(0xFF([0-9A-Fa-f]{6})\)", re.M)
TEXT_COLORS = ["Text", "TextMuted", "Primary", "Secondary", "Error"]


def lum(h: str) -> float:
    c = [int(h[i : i + 2], 16) / 255 for i in (0, 2, 4)]
    c = [x / 12.92 if x <= 0.03928 else ((x + 0.055) / 1.055) ** 2.4 for x in c]
    return 0.2126 * c[0] + 0.7152 * c[1] + 0.0722 * c[2]


def ratio(a: str, b: str) -> float:
    la, lb = lum(a), lum(b)
    if la < lb:
        la, lb = lb, la
    return (la + 0.05) / (lb + 0.05)


def check(tokens_kt: Path):
    tokens = dict(COLOR_LINE.findall(tokens_kt.read_text(encoding="utf-8")))
    problems, rows = [], []
    for theme in ("Light", "Dark"):
        for bg in ("Background", "Surface"):
            for t in TEXT_COLORS:
                fg, back = tokens.get(theme + t), tokens.get(theme + bg)
                if fg is None or back is None:
                    problems.append(f"missing token {theme}{t} or {theme}{bg}")
                    continue
                r = ratio(fg, back)
                rows.append((theme, t, bg, r))
                if r < 4.5:
                    problems.append(f"{theme}{t} on {theme}{bg}: {r:.2f}:1 is below 4.5:1")
    on_primary = [("Light", "OnPrimary", "Primary"), ("Dark", "OnPrimary", "Primary")]
    for theme, fg, bg in on_primary:
        a, b = tokens.get(theme + fg), tokens.get(theme + bg)
        if a is None or b is None:
            problems.append(f"missing token {theme}{fg} or {theme}{bg}")
        elif ratio(a, b) < 4.5:
            problems.append(f"{theme}{fg} on {theme}{bg}: {ratio(a, b):.2f}:1 is below 4.5:1")
    return problems, rows


def main(argv):
    root = Path(argv[1]).resolve() if len(argv) > 1 else Path.cwd()
    kt = next(root.glob("core/designsystem/src/main/kotlin/**/Tokens.kt"))
    problems, rows = check(kt)
    for theme, t, bg, r in rows:
        print(f"{theme:5} {t:10} on {bg:10} {r:5.2f}:1")
    for p in problems:
        print(p)
    print(f"check_contrast: {len(problems)} problem(s)")
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
