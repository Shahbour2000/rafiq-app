#!/bin/sh
# Runs the instrumented tests on the booted emulator and keeps EVERYTHING needed to diagnose a failure in
# $DIAG (default emulator-diagnostics/): Gradle log, JUnit XML + HTML reports, logcat, adb and device state.
# Usage: ci_emulator_test.sh <logfile>      (the logfile is also kept for annotation)
LOG="$1"
DIAG="${DIAG:-emulator-diagnostics}"
mkdir -p "$DIAG"
{
  adb wait-for-device
  echo "== adb devices =="; adb devices -l
  echo "== device =="
  for p in ro.build.version.sdk ro.build.version.release ro.product.cpu.abi ro.build.type persist.sys.locale ro.product.locale; do
    echo "$p=$(adb shell getprop $p | tr -d '\r')"
  done
  echo "== boot_completed =="; adb shell getprop sys.boot_completed
} > "$DIAG/adb-state-before.txt" 2>&1
cat "$DIAG/adb-state-before.txt"
adb logcat -c

gradle --no-daemon --console=plain --stacktrace :app:connectedDebugAndroidTest > "$LOG" 2>&1
STATUS=$?

{
  echo "gradle exit status: $STATUS"
  echo "== adb devices =="; adb devices -l
  echo "== app locales (system) =="; adb shell cmd locale get-app-locales com.rafiq.app 2>&1
  echo "== system locale =="; adb shell getprop persist.sys.locale
} > "$DIAG/adb-state-after.txt" 2>&1
adb logcat -d -v threadtime > "$DIAG/logcat.txt" 2>&1
cp "$LOG" "$DIAG/gradle.log"
[ -d app/build/reports/androidTests ] && cp -r app/build/reports/androidTests "$DIAG/reports-androidTests"
[ -d app/build/outputs/androidTest-results ] && cp -r app/build/outputs/androidTest-results "$DIAG/androidTest-results"
python3 tools/ci_junit_summary.py app/build/outputs/androidTest-results --title "Instrumented tests (API $(adb shell getprop ro.build.version.sdk | tr -d '\r'))" > "$DIAG/junit-summary.md" 2>&1
cat "$DIAG/junit-summary.md"
tail -n 40 "$LOG"
exit $STATUS
