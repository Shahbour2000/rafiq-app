#!/usr/bin/env python3
"""Manifest security baseline check (0005 R12). Usage: check_manifest.py [repo_root]
   or: check_manifest.py --apk AAPT2 APK...  (the permissions of the built APK, libraries' manifests merged in)
Fails on: no allowBackup=false; usesCleartextTraffic not false; missing backup rule files; a
uses-permission outside ALLOWED_PERMISSIONS (and any uses-permission-sdk-23); an exported component that is
neither a MAIN/LAUNCHER entry nor listed in SYSTEM_BOUND_SERVICES with its system permission; a specialUse
foreground service without its written justification; missing autoStoreLocales metadata; a network security
configuration that is missing, permits cleartext anywhere, trusts other than the system's certificates or has
debug overrides.
"""
import re
import subprocess
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

A = "{http://schemas.android.com/apk/res/android}"

# Every entry needs a recorded reason (docs/DECISIONS/0017). Adding one is an owner decision, not a build fix.
ALLOWED_PERMISSIONS = {
    # The floating counter's window dies with a cached process; a foreground service keeps the process while
    # the counter is on screen.
    "android.permission.FOREGROUND_SERVICE",
    # Required from API 34 for the specialUse type: no other foreground service type describes a counter window.
    "android.permission.FOREGROUND_SERVICE_SPECIAL_USE",
    # Draws the counter over other apps. The user grants it by hand in system settings.
    "android.permission.SYSTEM_ALERT_WINDOW",
    # Reminders (docs/DECISIONS/0034, owner 2026-12-30): showing them, and arming them again after a restart.
    "android.permission.POST_NOTIFICATIONS",
    "android.permission.RECEIVE_BOOT_COMPLETED",
    # Reminders at their time (docs/DECISIONS/0069, B22). The user grants it in system settings.
    "android.permission.SCHEDULE_EXACT_ALARM",
}

# Exported services the system itself binds: only a holder of the named permission can reach them.
SYSTEM_BOUND_SERVICES = {
    # The Quick Settings tile. BIND_QUICK_SETTINGS_TILE is held by the system alone.
    ".CounterTileService": "android.permission.BIND_QUICK_SETTINGS_TILE",
}
SPECIAL_USE_PROPERTY = "android.app.PROPERTY_SPECIAL_USE_FGS_SUBTYPE"


def network_problems(app, res: Path):
    ref = app.get(A + "networkSecurityConfig")
    if not ref:
        return ["android:networkSecurityConfig missing"]
    path = res / "xml" / (ref.split("/")[-1] + ".xml")
    if not path.exists():
        return [f"android:networkSecurityConfig points to a missing file ({ref})"]
    config = ET.parse(path).getroot()
    problems = []
    base = config.find("base-config")
    if base is None or base.get("cleartextTrafficPermitted") != "false":
        problems.append(f"{path.name}: base-config must set cleartextTrafficPermitted to false")
    if any(el.get("cleartextTrafficPermitted") == "true" for el in config.iter()):
        problems.append(f"{path.name}: cleartext is permitted")
    if any(el.get("src") != "system" for el in config.iter("certificates")):
        problems.append(f"{path.name}: only the system's certificates are trusted")
    if config.find("debug-overrides") is not None:
        problems.append(f"{path.name}: debug-overrides is not used here")
    return problems


def check(manifest: Path):
    problems = []
    root = ET.parse(manifest).getroot()
    app = root.find("application")
    if app is None:
        return ["no <application>"]
    if app.get(A + "allowBackup") != "false":
        problems.append("android:allowBackup must be false")
    if app.get(A + "usesCleartextTraffic") != "false":
        problems.append("android:usesCleartextTraffic must be false")
    res = manifest.parent / "res"
    problems += network_problems(app, res)
    for attr, kind in (("dataExtractionRules", "xml"), ("fullBackupContent", "xml")):
        ref = app.get(A + attr)
        if not ref:
            problems.append(f"android:{attr} missing")
        elif not (res / kind / (ref.split("/")[-1] + ".xml")).exists():
            problems.append(f"android:{attr} points to a missing file ({ref})")
    for el in root.findall("uses-permission"):
        if el.get(A + "name") not in ALLOWED_PERMISSIONS:
            problems.append(f"permission not in the allowlist: {el.get(A + 'name')}")
    for el in root.findall("uses-permission-sdk-23"):
        problems.append(f"uses-permission-sdk-23 is not used here: {el.get(A + 'name')}")
    for s in app.findall("service"):
        if "specialUse" in (s.get(A + "foregroundServiceType") or ""):
            why = [p.get(A + "value") for p in s.findall("property") if p.get(A + "name") == SPECIAL_USE_PROPERTY]
            if not (why and why[0]):
                problems.append(f"specialUse service without {SPECIAL_USE_PROPERTY}: {s.get(A + 'name')}")
    for comp in list(app.findall("activity")) + list(app.findall("service")) + list(app.findall("receiver")) + list(app.findall("provider")):
        if comp.get(A + "exported") != "true":
            continue
        launcher = any(
            any(a.get(A + "name") == "android.intent.action.MAIN" for a in f.findall("action"))
            and any(c.get(A + "name") == "android.intent.category.LAUNCHER" for c in f.findall("category"))
            for f in comp.findall("intent-filter")
        )
        bound_by_system = (
            comp.tag == "service"
            and comp.get(A + "name") in SYSTEM_BOUND_SERVICES
            and comp.get(A + "permission") == SYSTEM_BOUND_SERVICES[comp.get(A + "name")]
        )
        if not launcher and not bound_by_system:
            problems.append(f"exported component without launcher filter: {comp.get(A + 'name')}")
    locale_service = [s for s in app.findall("service") if s.get(A + "name", "").endswith("AppLocalesMetadataHolderService")]
    if not locale_service:
        problems.append("AppLocalesMetadataHolderService missing (language persistence on API 26-32)")
    else:
        s = locale_service[0]
        meta = {m.get(A + "name"): m.get(A + "value") for m in s.findall("meta-data")}
        if meta.get("autoStoreLocales") != "true":
            problems.append("autoStoreLocales must be true")
        if s.get(A + "enabled") != "false" or s.get(A + "exported") != "false":
            problems.append("locale service must be enabled=false and exported=false")
    if not (res / "resources.properties").exists():
        problems.append("res/resources.properties (unqualifiedResLocale) missing")
    if (res / "xml" / "locales_config.xml").exists():
        problems.append("hand-written locales_config.xml conflicts with generateLocaleConfig (0005 R11)")
    return problems


# androidx.core declares and uses this one, under the app's own name, to keep runtime receivers private.
OWN_PERMISSION = ".DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"
USES = re.compile(r"^(uses-permission(?:-sdk-23)?): name='([^']+)'")


def apk_problems(dump: str):
    """Reads the output of `aapt2 dump permissions`."""
    package = re.search(r"^package: (\S+)", dump, re.M)
    if not package:
        return ["the dump names no package: nothing was checked"]
    allowed = ALLOWED_PERMISSIONS | {package.group(1) + OWN_PERMISSION}
    problems = []
    for found in filter(None, map(USES.match, dump.splitlines())):
        element, name = found.groups()
        if element != "uses-permission":
            problems.append(f"{element} is not used here: {name}")
        elif name not in allowed:
            problems.append(f"permission not in the allowlist: {name}")
    return problems


def check_apks(aapt2: str, apks):
    problems = []
    for apk in apks:
        run = subprocess.run([aapt2, "dump", "permissions", apk], capture_output=True, text=True)
        if run.returncode:
            found = [f"aapt2 failed: {run.stderr.strip()}"]
        else:
            found = apk_problems(run.stdout)
        problems += [f"{Path(apk).name}: {p}" for p in found]
    return problems


def main(argv):
    if argv[1:2] == ["--apk"]:
        if len(argv) < 4:
            print("check_manifest: --apk needs aapt2 and at least one APK")
            return 2
        return report(check_apks(argv[2], argv[3:]))
    root = Path(argv[1]).resolve() if len(argv) > 1 else Path.cwd()
    manifest = root / "app" / "src" / "main" / "AndroidManifest.xml"
    return report(check(manifest))


def report(problems):
    for p in problems:
        print(p)
    print(f"check_manifest: {len(problems)} problem(s)")
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
