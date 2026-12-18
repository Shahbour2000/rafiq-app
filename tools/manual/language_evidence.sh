#!/bin/sh
# Evidence helper for the MANUAL language tests (docs/MANUAL_LANGUAGE_VERIFICATION.md). It only runs adb commands and
# writes plain files; it never taps the screen, never changes the app language and never deletes anything.
# NOT executed on any device by its author: run `info` first and read its output before trusting the rest.
#
# Usage: language_evidence.sh <info|shot|launch|kill|locales> <output-dir> [name]
#   info    device facts + EMULATOR/PHYSICAL classification (do this first, once per device)
#   shot    screenshot to <output-dir>/<name>.png          (name = the matrix cell, e.g. S2-after-English)
#   launch  cold-start the app and record the launch time
#   kill    force-stop the app, prove the process is gone, record the stored app locale (S5)
#   locales record the app locale held by the system (API 33+ only; empty on 26-32 is normal)
# Env: APP_ID (default com.rafiq.app), ANDROID_SERIAL (when more than one device is connected).
APP_ID="${APP_ID:-com.rafiq.app}"
CMD="$1"; OUT="$2"; NAME="${3:-shot}"
[ -n "$CMD" ] && [ -n "$OUT" ] || { sed -n 2,13p "$0"; exit 2; }
mkdir -p "$OUT" || exit 2
LOG="$OUT/evidence-log.txt"
stamp() { date '+%Y-%m-%dT%H:%M:%S%z'; }
prop() { adb shell getprop "$1" | tr -d '\r'; }
note() { echo "[$(stamp)] $*" | tee -a "$LOG"; }

case "$CMD" in
  info)
    qemu=$(prop ro.kernel.qemu); hw=$(prop ro.hardware)
    kind=PHYSICAL
    { [ "$qemu" = "1" ] || echo "$hw" | grep -q -i -E "ranchu|goldfish"; } && kind=EMULATOR
    {
      echo "classification: $kind   (ro.kernel.qemu='$qemu' ro.hardware='$hw'; EMULATOR results never count as physical-device results)"
      echo "manufacturer: $(prop ro.product.manufacturer)"
      echo "model: $(prop ro.product.model)"
      echo "android: $(prop ro.build.version.release)  api: $(prop ro.build.version.sdk)"
      echo "build display id: $(prop ro.build.display.id)"
      echo "security patch: $(prop ro.build.version.security_patch)"
      echo "system locale: $(prop persist.sys.locale) / $(prop ro.product.locale)"
      echo "app installed: $(adb shell pm list packages "$APP_ID" | tr -d '\r' | grep -x "package:$APP_ID" || echo NO)"
      adb shell dumpsys package "$APP_ID" | tr -d '\r' | grep -E "versionName|versionCode|debuggable|flags=" | head -4
    } | tee "$OUT/device-info.txt" | tee -a "$LOG"
    ;;
  shot)
    adb exec-out screencap -p > "$OUT/$NAME.png" && note "screenshot saved: $OUT/$NAME.png"
    ;;
  launch)
    note "cold start requested (am start -W)"
    adb shell am force-stop "$APP_ID"
    adb shell am start -W -n "$APP_ID/.MainActivity" | tr -d '\r' | tee "$OUT/launch-$NAME.txt" | tee -a "$LOG"
    ;;
  kill)
    note "pid before: '$(adb shell pidof "$APP_ID" | tr -d '\r')'"
    adb shell am force-stop "$APP_ID"
    sleep 2
    after=$(adb shell pidof "$APP_ID" | tr -d '\r')
    note "pid after force-stop: '$after' (must be empty)"
    note "system app locales: $(adb shell cmd locale get-app-locales "$APP_ID" 2>&1 | tr -d '\r')"
    if [ -n "$after" ]; then note "FAIL: the process is still alive, this is NOT a process-death test"; exit 1; fi
    note "process is gone: now open the app yourself (or run: $0 launch $OUT $NAME) and read the language"
    ;;
  locales)
    note "system app locales: $(adb shell cmd locale get-app-locales "$APP_ID" 2>&1 | tr -d '\r')"
    ;;
  *) echo "unknown command: $CMD" >&2; exit 2 ;;
esac
