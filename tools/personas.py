#!/usr/bin/env python3
"""The design personas on a booted emulator (docs/DECISIONS/0068): set one up, open each main screen through the
UI, keep a screenshot of every page and the logcat, and write JUnit XML. Nothing in the app is changed for it.

It proves that a screen opens in that language and does not crash. Whether the layout reads well is for a person
looking at the screenshots.

Usage: personas.py run --persona ID --apk APK --out DIR
       personas.py report DIR
A persona that fails never fails the command: the report carries it.
"""
import argparse
import os
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET
from pathlib import Path

APP_ID = "com.rafiq.app"
# 720 px at 360 dpi is 320 dp wide.
SIZE, DENSITY = "720x1280", "360"
WIDTH, HEIGHT = (int(v) for v in SIZE.split("x"))
PERSONAS = {"ar-1": ("ar", "1.0"), "ar-2": ("ar", "2.0"), "en-2": ("en", "2.0")}
# screen, the string of the home button that opens it, a string that only this screen (or home) shows at its top
SCREENS = (
    ("home", None, "shell_tagline"),
    ("reminders", "reminder_channel", "reminders_explain"),

    ("tasbeeh", "tasbeeh_title", "tasbeeh_tap"),
    ("library", "library_title", "library_by_occasion"),
    ("prayer", "prayer_title", "prayer_explain"),
)
STEPS = ("install", "persona", *(s for s, _, _ in SCREENS), "no crash")
MAX_PAGES = 8
TRIES = 10


class Failed(Exception):
    pass


def adb(*args):
    return subprocess.run(["adb", *args], capture_output=True, timeout=120).stdout


def load_strings(root, language):
    folder = "values-ar" if language == "ar" else "values"
    strings = {}
    for name in ("values", folder):
        tree = ET.parse(Path(root) / "app/src/main/res" / name / "strings.xml")
        for node in tree.getroot().iter("string"):
            strings[node.get("name")] = re.sub(r"\\(['\"])", r"\1", node.text or "")
    return strings


def centre(dump, text):
    """The middle of the first node that shows [text], or None."""
    for node in ET.fromstring(dump).iter("node"):
        if text in (node.get("text"), node.get("content-desc")):
            left, top, right, bottom = map(int, re.findall(r"\d+", node.get("bounds")))

            return (left + right) // 2, (top + bottom) // 2
    return None


class Phone:
    def __init__(self, call, out, sleep):
        self.call, self.out, self.sleep = call, out, sleep

    def shell(self, *args):
        return self.call("shell", *args).decode("utf-8", "replace").strip()

    def dump(self):
        for _ in range(TRIES):
            self.shell("rm", "-f", "/sdcard/ui.xml")
            self.shell("uiautomator", "dump", "/sdcard/ui.xml")
            text = self.call("exec-out", "cat", "/sdcard/ui.xml").decode("utf-8", "replace")
            if text.rstrip().endswith("</hierarchy>"):
                return text
            self.sleep(1)
        raise Failed("the screen could not be read")

    def swipe_up(self):
        x = str(WIDTH // 2)
        self.shell("input", "swipe", x, str(HEIGHT * 3 // 4), x, str(HEIGHT // 3), "400")
        self.sleep(1)

    def await_text(self, text):
        for _ in range(TRIES):
            if centre(self.dump(), text):
                return
            self.sleep(1)
        raise Failed(f"never showed '{text}'")


    def tap(self, text):
        """Scrolls down until [text] is there, then taps it."""
        for _ in range(MAX_PAGES):
            dump = self.dump()
            found = centre(dump, text)
            # Not in the bottom strip, where the system's navigation takes the tap.
            if found and found[1] < HEIGHT * 0.9:
                break
            self.swipe_up()
            if self.dump() == dump:
                break
        found = centre(self.dump(), text)
        if not found:
            raise Failed(f"no '{text}' to tap")
        self.shell("input", "tap", str(found[0]), str(found[1]))
        self.sleep(1)

    def shot(self, name):
        (self.out / f"{name}.png").write_bytes(self.call("exec-out", "screencap", "-p"))

    def pages(self, screen):
        for page in range(1, MAX_PAGES + 1):
            before = self.dump()
            self.shot(f"{screen}-{page}")
            self.swipe_up()
            if self.dump() == before:
                return

    def open_home(self, strings):
        self.shell("am", "force-stop", APP_ID)
        self.shell("am", "start", "-W", "-n", f"{APP_ID}/.MainActivity")

        self.await_text(strings["shell_tagline"])


def install(phone, apk):
    result = phone.call("install", "-r", str(apk)).decode("utf-8", "replace")
    if "Success" not in result:
        raise Failed(f"install: {result.strip()}")


def become(phone, language, font):
    """The app's own language (Android 13's per-app setting, no root), the font size and a 320 dp screen."""
    phone.shell("wm", "size", SIZE)
    phone.shell("wm", "density", DENSITY)
    phone.shell("settings", "put", "system", "font_scale", font)
    phone.shell("cmd", "locale", "set-app-locales", APP_ID, "--locales", language)
    for command, wanted in (
        (("wm", "size"), SIZE),
        (("wm", "density"), DENSITY),
        (("settings", "get", "system", "font_scale"), font),
        (("cmd", "locale", "get-app-locales", APP_ID), f"[{language}]"),
    ):
        said = phone.shell(*command)
        if wanted not in said:
            raise Failed(f"{' '.join(command)} says '{said}', not {wanted}")


def visit(phone, strings, screen, button, marker):
    phone.open_home(strings)
    if button:
        phone.tap(strings[button])
        phone.await_text(strings[marker])
    phone.pages(screen)

    if not phone.shell("pidof", APP_ID):
        raise Failed("the app is no longer running")


def no_crash(phone):
    log = phone.call("logcat", "-d", "-v", "threadtime").decode("utf-8", "replace")
    (phone.out / "logcat.txt").write_text(log, encoding="utf-8")
    crash = re.search(rf"FATAL EXCEPTION.*\n.*Process: {re.escape(APP_ID)}\b|ANR in {re.escape(APP_ID)}\b", log)
    if crash:
        raise Failed(crash.group(0))


def write_results(path, persona, results):
    suite = ET.Element("testsuite", name=f"persona {persona}", tests=str(len(results)))
    for step, (status, message) in results.items():
        case = ET.SubElement(suite, "testcase", classname=persona, name=step)
        if status != "passed":
            ET.SubElement(case, "failure" if status == "failed" else "skipped", message=message)
    ET.ElementTree(suite).write(path, encoding="utf-8", xml_declaration=True)


def read_results(path):
    results = {}
    for case in ET.parse(path).getroot().iter("testcase"):
        tags = [child.tag for child in case]
        results[case.get("name")] = "failed" if "failure" in tags else "skipped" if "skipped" in tags else "passed"
    return results


def run_persona(root, persona, apk, out, call=adb, sleep=time.sleep):
    language, font = PERSONAS[persona]
    out.mkdir(parents=True, exist_ok=True)

    phone = Phone(call, out, sleep)
    strings = load_strings(root, language)
    steps = {"install": lambda: install(phone, apk), "persona": lambda: become(phone, language, font)}
    for screen, button, marker in SCREENS:
        steps[screen] = lambda s=screen, b=button, m=marker: visit(phone, strings, s, b, m)
    steps["no crash"] = lambda: no_crash(phone)

    # Written before each step too, so a run that is killed leaves the rest marked as not tried.
    results = {step: ("skipped", "not tried") for step in STEPS}
    write_results(out / "results.xml", persona, results)
    phone.call("logcat", "-c")
    for step in STEPS:
        try:
            steps[step]()
            results[step] = ("passed", "")
        except Exception as error:
            results[step] = ("failed", str(error))
            try:
                phone.shot(f"{step.replace(' ', '-')}-failed")
            except Exception:
                pass
        print(f"{persona} {step}: {results[step][0]} {results[step][1]}", flush=True)
        write_results(out / "results.xml", persona, results)
        if step in ("install", "persona") and results[step][0] == "failed":
            break


def report(folder):
    """The markdown for every persona, and one line for each that did not pass."""
    lines = ["## Design personas", "", "| الشخصية | النتيجة | فشل | ما اتجربش |", "| --- | --- | --- | --- |"]
    warnings, shots = [], []
    for persona in PERSONAS:

        path = folder / f"persona-{persona}" / "results.xml"
        try:
            results = read_results(path)
        except (OSError, ET.ParseError):
            results = {}
        failed = [step for step, status in results.items() if status == "failed"]
        untried = [step for step in STEPS if results.get(step, "skipped") == "skipped"]
        if failed:
            verdict = "فشلت"
        elif len(untried) == len(STEPS):
            verdict = "ما اتجربتش"
        elif untried:
            verdict = "ناقصة"
        else:
            verdict = "نجحت"
        lines.append(f"| {persona} | {verdict} | {', '.join(failed) or '-'} | {', '.join(untried) or '-'} |")
        if verdict != "نجحت":
            warnings.append(f"persona {persona}: {verdict} {', '.join(failed or untried)}")
        if path.is_file():
            for case in ET.parse(path).getroot().iter("testcase"):
                node = case.find("failure")
                if node is not None:
                    shots.append(f"- `{persona}` {case.get('name')}: {node.get('message')}")
            names = sorted(p.name for p in path.parent.glob("*.png"))
            shots += [f"- [{persona}/{n}](persona-{persona}/{n})" for n in names]
    lines += ["", "The screenshots show the layout; no step judges it.", "", *shots]
    return "\n".join(lines) + "\n", warnings


def main(argv):
    parser = argparse.ArgumentParser()
    commands = parser.add_subparsers(dest="command", required=True)

    one = commands.add_parser("run")
    one.add_argument("--persona", required=True, choices=PERSONAS)
    one.add_argument("--apk", required=True, type=Path)
    one.add_argument("--out", required=True, type=Path)
    commands.add_parser("report").add_argument("folder", type=Path)
    args = parser.parse_args(argv[1:])

    if args.command == "run":
        run_persona(Path(__file__).resolve().parents[1], args.persona, args.apk, args.out)
        return 0
    args.folder.mkdir(parents=True, exist_ok=True)
    text, warnings = report(args.folder)
    (args.folder / "REPORT.md").write_text(text, encoding="utf-8")
    if "GITHUB_STEP_SUMMARY" in os.environ:
        with open(os.environ["GITHUB_STEP_SUMMARY"], "a", encoding="utf-8") as summary:
            # The links work inside the artifact, not on the run's page.
            summary.write(re.sub(r"\[([^\]]+)\]\([^)]+\)", r"\1", text))
    print(text)
    for warning in warnings:
        print(f"::warning title=Design personas::{warning}")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
