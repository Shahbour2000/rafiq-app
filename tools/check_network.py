#!/usr/bin/env python3
"""Network and logging rules of plan section 15. Usage: check_network.py [repo_root]
Fails on: a web address in a string or resource of the app whose host is not in ALLOWED_HOSTS; any cleartext
address; a crash reporting, analytics or advertising library in the version catalog or a build file.
"""
import re
import sys
from pathlib import Path

# Hosts the app may name. It calls none yet; the plan allows our backend and GitHub, each added with its reason.
ALLOWED_HOSTS = set()

# Only inside quotes or element text: a comment cannot be called.
IN_KOTLIN = re.compile(r'"[^"\n]*?(https?)://([A-Za-z0-9][A-Za-z0-9.-]*)')
IN_XML = re.compile(r"""(?:["'>])[^"'<>\n]*?(https?)://([A-Za-z0-9][A-Za-z0-9.-]*)""")
XML_COMMENT = re.compile(r"<!--.*?-->", re.S)
XML_NAMESPACE = re.compile(r"""xmlns(?::\w+)?\s*=\s*(["']).*?\1""")

LIBRARY = re.compile(
    r"crashlytics|firebase-crash(?!lytics)|firebase-analytics|play-services-analytics|play-services-ads|io\.sentry"
    r"|bugsnag|ch\.acra|appcenter|datadoghq|instabug|newrelic|mixpanel|amplitude|appsflyer|com\.adjust"
    r"|facebook\.android|segment\.analytics|posthog|countly|matomo",
    re.I,
)


def blank(match):
    """Removes a span and keeps its line breaks, so that later line numbers stay right."""
    return "\n" * match.group(0).count("\n")


def app_sources(root: Path):
    for main in [root / "app" / "src", *sorted(root.glob("core/*/src"))]:
        for set_dir in sorted(main.glob("*")):
            if set_dir.name.lower().startswith(("test", "androidtest")):
                continue
            yield from sorted(p for p in set_dir.rglob("*") if p.suffix in (".kt", ".java", ".xml"))


def addresses(path: Path):
    text = path.read_text(encoding="utf-8")
    pattern = IN_KOTLIN
    if path.suffix == ".xml":
        pattern = IN_XML
        text = XML_NAMESPACE.sub(blank, XML_COMMENT.sub(blank, text))
    for found in pattern.finditer(text):
        yield text.count("\n", 0, found.start(1)) + 1, found.group(1), found.group(2).lower().rstrip(".")


def build_files(root: Path):
    yield from sorted(root.glob("gradle/*.toml"))
    yield from sorted(p for p in root.rglob("*.gradle.kts") if "build" not in p.relative_to(root).parts[:-1])


def check(root: Path):
    problems = []
    for path in app_sources(root):
        name = path.relative_to(root).as_posix()
        for line, scheme, host in addresses(path):
            if scheme == "http":
                problems.append(f"{name}:{line}: cleartext address: {host}")
            elif host not in ALLOWED_HOSTS:
                problems.append(f"{name}:{line}: address of a host that is not allowed: {host}")
    for path in build_files(root):
        name = path.relative_to(root).as_posix()
        for number, text in enumerate(path.read_text(encoding="utf-8").splitlines(), 1):
            if text.lstrip().startswith(("#", "//")):
                continue
            found = LIBRARY.search(text)
            if found:
                problems.append(f"{name}:{number}: crash reporting or analytics library: {found.group(0).lower()}")
    return problems


def main(argv):
    problems = check(Path(argv[1]).resolve() if len(argv) > 1 else Path.cwd())
    for p in problems:
        print(p)
    print(f"check_network: {len(problems)} problem(s)")
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
