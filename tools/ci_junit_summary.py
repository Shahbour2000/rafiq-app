#!/usr/bin/env python3
"""Summarises JUnit XML reports (Android instrumented results or Gradle unit tests) so a failure shows the failing
test, its assertion text (expected/actual) and the tests that actually executed.
Usage: ci_junit_summary.py <dir-or-file>... [--title TITLE]
Prints a markdown summary on stdout (append it to $GITHUB_STEP_SUMMARY) and GitHub ::error annotations on stderr-free
stdout lines starting with '::error'. Exit code 0 always; the test task's own status decides the job result.
"""
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

MAX_TEXT = 1500


def esc(s):
    return s.replace("%", "%25").replace("\r", "%0D").replace("\n", "%0A")


def collect(paths):
    files = []
    for p in map(Path, paths):
        if p.is_file():
            files.append(p)
        elif p.is_dir():
            files.extend(sorted(p.rglob("*.xml")))
    return files


def parse(files):
    cases = []
    for f in files:
        try:
            root = ET.parse(f).getroot()
        except ET.ParseError:
            continue
        for tc in root.iter("testcase"):
            status, text = "PASS", ""
            for tag, label in (("failure", "FAIL"), ("error", "FAIL"), ("skipped", "SKIPPED")):
                node = tc.find(tag)
                if node is not None:
                    status = label
                    text = ((node.get("message") or "") + "\n" + (node.text or "")).strip()[:MAX_TEXT]
                    break
            cases.append((tc.get("classname", ""), tc.get("name", ""), status, text, f.name))
    return cases


def summarise(cases, title):
    out = [f"### {title}", ""]
    if not cases:
        out.append("**No JUnit results found** (the tests did not run, or no report was written).")
        return "\n".join(out), []
    failed = [c for c in cases if c[2] == "FAIL"]
    out.append(f"{len(cases)} test(s) executed, {len(failed)} failed, {sum(1 for c in cases if c[2] == 'SKIPPED')} skipped.")
    out.append("")
    out.append("| Result | Test | Report |")
    out.append("| --- | --- | --- |")
    for cls, name, status, _, fname in cases:
        out.append(f"| {status} | `{cls}#{name}` | {fname} |")
    for cls, name, _, text, _ in failed:
        out += ["", f"**{cls}#{name}**", "```", text, "```"]
    return "\n".join(out), failed


def main(argv):
    args = argv[1:]
    title = "Test results"
    if "--title" in args:
        i = args.index("--title")
        title = args[i + 1]
        del args[i:i + 2]
    md, failed = summarise(parse(collect(args)), title)
    print(md)
    for cls, name, _, text, _ in failed:
        print(f"::error title={esc(title)}: {esc(cls + '#' + name)}::{esc(text)}")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
