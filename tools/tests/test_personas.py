"""tools/personas.py: a fake device stands in for adb, so no Android SDK is needed."""

import sys
import tempfile
import unittest
import xml.etree.ElementTree as ET
from pathlib import Path
from xml.sax.saxutils import quoteattr

import yaml

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / "tools"))
import personas  # noqa: E402

STRINGS = personas.load_strings(ROOT, "en")
MARKERS = {screen: STRINGS[marker] for screen, _, marker in personas.SCREENS}
BUTTONS = {STRINGS[button]: screen for screen, button, _ in personas.SCREENS if button}


class FakePhone:
    """Home lists the buttons; tapping one shows that screen's marker."""

    def __init__(self, missing=(), log="", install="Success"):
        self.missing, self.log, self.install = missing, log, install
        self.screen, self.settings, self.commands = "home", {}, []

    def __call__(self, *args):
        self.commands.append(" ".join(args))
        line = " ".join(args)
        if args[0] == "install":
            return self.install.encode()
        if "force-stop" in line:
            self.screen = "home"

        if "settings put system font_scale" in line:
            self.settings["font"] = args[-1]
        if "settings get system font_scale" in line:
            return self.settings.get("font", "").encode()
        if "set-app-locales" in line:
            self.settings["locale"] = args[-1]
        if "get-app-locales" in line:
            return f"Locales for x are [{self.settings.get('locale', '')}]".encode()
        if line == "shell wm size":
            return b"Override size: 720x1280"
        if line == "shell wm density":
            return b"Override density: 360"
        if "input tap" in line:
            self.screen = list(BUTTONS.values())[int(args[-1]) // 100 - 1]
        if line.startswith("exec-out cat "):
            return self.dump().encode()
        if "screencap" in line:
            return b"\x89PNG"
        if "pidof" in line:
            return b"123"
        if "logcat -d" in line:
            return self.log.encode()
        return b""

    def dump(self):
        texts = [(MARKERS[self.screen], 50)]
        if self.screen == "home":
            texts += [(label, 100 * (i + 1)) for i, (label, screen) in enumerate(BUTTONS.items())
                      if screen not in self.missing]
        nodes = "".join(f'<node text={quoteattr(t)} content-desc="" bounds="[0,{y - 10}][200,{y + 10}]"/>'
                        for t, y in texts)
        return f"<hierarchy>{nodes}</hierarchy>"



def run(phone, persona="en-2"):
    out = Path(tempfile.mkdtemp())
    personas.run_persona(ROOT, persona, Path("app.apk"), out / f"persona-{persona}", phone, sleep=lambda _: None)
    return out


def statuses(out, persona="en-2"):
    return personas.read_results(out / f"persona-{persona}" / "results.xml")


class Run(unittest.TestCase):
    def test_every_screen_is_opened_and_photographed(self):
        out = run(FakePhone())

        self.assertEqual(set(statuses(out).values()), {"passed"})
        for screen, _, _ in personas.SCREENS:
            self.assertTrue((out / "persona-en-2" / f"{screen}-1.png").exists(), screen)

    def test_the_persona_is_applied_to_the_phone(self):
        phone = FakePhone()
        run(phone)

        self.assertIn("shell settings put system font_scale 2.0", phone.commands)
        self.assertIn("shell cmd locale set-app-locales com.rafiq.app --locales en", phone.commands)
        self.assertIn("shell wm density 360", phone.commands)

    def test_a_screen_with_no_way_in_fails_and_the_rest_still_run(self):
        result = statuses(run(FakePhone(missing=("library",))))

        self.assertEqual(result["library"], "failed")

        self.assertEqual(result["prayer"], "passed")

    def test_a_crash_in_the_log_is_a_failure(self):
        log = "E AndroidRuntime: FATAL EXCEPTION: main\nE AndroidRuntime: Process: com.rafiq.app, PID: 9\n"

        self.assertEqual(statuses(run(FakePhone(log=log)))["no crash"], "failed")

    def test_another_apps_crash_is_not_ours(self):
        log = "E AndroidRuntime: FATAL EXCEPTION: main\nE AndroidRuntime: Process: com.other, PID: 9\n"

        self.assertEqual(statuses(run(FakePhone(log=log)))["no crash"], "passed")

    def test_after_a_failed_install_nothing_else_counts_as_tried(self):
        result = statuses(run(FakePhone(install="Failure [INSTALL_FAILED]")))

        self.assertEqual(result["install"], "failed")
        self.assertEqual({v for k, v in result.items() if k != "install"}, {"skipped"})


class Report(unittest.TestCase):
    def test_a_persona_with_no_results_is_not_tried_rather_than_passed(self):
        out = run(FakePhone())

        text, warnings = personas.report(out)

        self.assertIn("| en-2 | نجحت |", text)
        self.assertIn("| ar-1 | ما اتجربتش |", text)
        self.assertIn("| ar-2 | ما اتجربتش |", text)
        self.assertEqual(len(warnings), 2)

    def test_a_failed_step_is_named(self):
        text, warnings = personas.report(run(FakePhone(missing=("library",))))


        self.assertIn("| en-2 | فشلت |", text)
        self.assertTrue(any("library" in w for w in warnings))

    def test_a_run_cut_short_is_incomplete(self):
        out = run(FakePhone())
        results = out / "persona-en-2" / "results.xml"
        tree = ET.parse(results)
        last = tree.getroot().findall("testcase")[-1]
        ET.SubElement(last, "skipped")
        tree.write(results)

        self.assertIn("| en-2 | ناقصة |", personas.report(out)[0])


class Workflow(unittest.TestCase):
    doc = yaml.safe_load((ROOT / ".github/workflows/personas.yml").read_text(encoding="utf-8"))

    def test_it_is_started_by_hand_only(self):
        # PyYAML reads the key `on` as the boolean True.
        self.assertEqual(list(self.doc[True]), ["workflow_dispatch"])

    def test_it_runs_every_persona_the_report_expects(self):
        matrix = self.doc["jobs"]["persona"]["strategy"]["matrix"]["persona"]

        self.assertEqual(matrix, list(personas.PERSONAS))


if __name__ == "__main__":
    unittest.main()

