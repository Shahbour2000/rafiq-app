#!/usr/bin/env python3
"""Manifest security baseline check (0005 R12). Usage: check_manifest.py [repo_root]
Fails on: no allowBackup=false; usesCleartextTraffic not false; missing backup rule files; any
uses-permission (Phase 0 has none); an exported component without a MAIN/LAUNCHER filter (except the
androidx locale service which must be exported=false); missing autoStoreLocales metadata.
"""
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

A = "{http://schemas.android.com/apk/res/android}"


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
    for attr, kind in (("dataExtractionRules", "xml"), ("fullBackupContent", "xml")):
        ref = app.get(A + attr)
        if not ref:
            problems.append(f"android:{attr} missing")
        elif not (res / kind / (ref.split("/")[-1] + ".xml")).exists():
            problems.append(f"android:{attr} points to a missing file ({ref})")
    for tag in ("uses-permission", "uses-permission-sdk-23"):
        for el in root.findall(tag):
            problems.append(f"permission declared in Phase 0: {el.get(A + 'name')}")
    for comp in list(app.findall("activity")) + list(app.findall("service")) + list(app.findall("receiver")) + list(app.findall("provider")):
        if comp.get(A + "exported") != "true":
            continue
        launcher = any(
            any(a.get(A + "name") == "android.intent.action.MAIN" for a in f.findall("action"))
            and any(c.get(A + "name") == "android.intent.category.LAUNCHER" for c in f.findall("category"))
            for f in comp.findall("intent-filter")
        )
        if not launcher:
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


def main(argv):
    root = Path(argv[1]).resolve() if len(argv) > 1 else Path.cwd()
    manifest = root / "app" / "src" / "main" / "AndroidManifest.xml"
    problems = check(manifest)
    for p in problems:
        print(p)
    print(f"check_manifest: {len(problems)} problem(s)")
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
