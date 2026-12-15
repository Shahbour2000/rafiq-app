#!/usr/bin/env python3
"""Informational APK size report (plan 28: never a limit or a gate). Usage: apk_size_report.py <apk>...
Prints a Markdown table; CI appends it to the job summary.
"""
import sys
import zipfile
from pathlib import Path


def report(apks):
    lines = ["## APK size report (informational)", "", "| File | Size (KiB) | Entries |", "| --- | --- | --- |"]
    for a in apks:
        p = Path(a)
        with zipfile.ZipFile(p) as z:
            n = len(z.namelist())
        lines.append(f"| `{p.name}` | {p.stat().st_size / 1024:.1f} | {n} |")
    return "\n".join(lines)


if __name__ == "__main__":
    print(report(sys.argv[1:]))
