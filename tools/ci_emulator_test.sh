#!/bin/sh
# Runs the instrumented tests on the booted emulator and keeps EVERYTHING needed to diagnose a failure in
# $DIAG (default emulator-diagnostics/): Gradle log, JUnit XML + HTML reports, logcat, adb and device state.
# Usage: ci_emulator_test.sh <logfile>      (the logfile is also kept for annotation)
LOG="$1"
DIAG="${DIAG:-emulator-diagnostics}"
# One place for the ids: if a debug applicationIdSuffix is ever added (open decision), change APP_ID only.
APP_ID="${APP_ID:-com.rafiq.app}"
PERSIST_CLASS="com.rafiq.app.LanguagePersistenceInstrumentedTest"
SHOT_CLASS="com.rafiq.app.SpecimenScreenshotTest"
COUNT_CLASS="com.rafiq.app.TasbeehPersistenceInstrumentedTest"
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

# The persistence class needs adb force-stop between two runs, and the screenshot class writes files that must be
# copied out before the app is uninstalled, so both are run below, not by Gradle (which uninstalls the app
# afterwards).
#
# The classes Gradle runs are named POSITIVELY, from the source tree, rather than excluded by name: a negative
# `notClass` gate is silently lost when the runner argument is not delivered, and then the screenshot class runs
# without its `-e specimenCapture true` and fails on its own assumption instead of skipping. That happened on
# API 35 in run 51352359057. tools/androidtest_classes.py lists every class that declares @Test, minus the two
# handled below, and exits non-zero when the list would be empty, so a new test class cannot be dropped silently.
GRADLE_CLASSES=$(python3 tools/androidtest_classes.py . --exclude "$PERSIST_CLASS" --exclude "$SHOT_CLASS" --exclude "$COUNT_CLASS") || {
  echo "could not determine the instrumented test classes to run" > "$LOG"
  STATUS=1
}
if [ -n "${GRADLE_CLASSES:-}" ]; then
  gradle --no-daemon --console=plain --stacktrace \
    -Pandroid.testInstrumentationRunnerArguments.class="$GRADLE_CLASSES" \
    :app:connectedDebugAndroidTest > "$LOG" 2>&1
  STATUS=$?
else
  echo "no instrumented test classes to run under Gradle" >> "$LOG"
  STATUS=${STATUS:-1}
fi

{
  echo "gradle exit status: $STATUS"
  echo "== adb devices =="; adb devices -l
  echo "== app locales (system) =="; adb shell cmd locale get-app-locales "$APP_ID" 2>&1
  echo "== system locale =="; adb shell getprop persist.sys.locale
} > "$DIAG/adb-state-after.txt" 2>&1
adb logcat -d -v threadtime > "$DIAG/logcat.txt" 2>&1
cp "$LOG" "$DIAG/gradle.log"
[ -d app/build/reports/androidTests ] && cp -r app/build/reports/androidTests "$DIAG/reports-androidTests"
[ -d app/build/outputs/androidTest-results ] && cp -r app/build/outputs/androidTest-results "$DIAG/androidTest-results"
python3 tools/ci_junit_summary.py app/build/outputs/androidTest-results --title "Instrumented tests (API $(adb shell getprop ro.build.version.sdk | tr -d '\r'))" > "$DIAG/junit-summary.md" 2>&1
cat "$DIAG/junit-summary.md"
tail -n 40 "$LOG"

# ---- Language persistence across PROCESS DEATH (acceptance A-0.2, S5 on an emulator) -------------------------
# Phase 1 taps Arabic in the UI on a clean install; the process is force-stopped; phase 2 starts a NEW process and
# must already be Arabic without any tap. A phase counts only if instrumentation reports OK AND its marker line
# is in logcat, so a skipped phase cannot pass. Not a physical-device result and not the device-reboot case (S6).
PSUM="$DIAG/persistence-summary.md"
APP_APK=$(find app/build/outputs/apk/debug -name '*.apk' 2>/dev/null | head -n 1)
TEST_APK=$(find app/build/outputs/apk/androidTest/debug -name '*.apk' 2>/dev/null | head -n 1)
PSTATUS=0
{
  echo "### Language persistence across process death (API $(adb shell getprop ro.build.version.sdk | tr -d '\r'))"
  echo
} > "$PSUM"

run_phase() { # $1 phase number, $2 test method, $3 marker expected in logcat
  adb logcat -c
  adb shell am instrument -w -e class "$PERSIST_CLASS#$2" -e persistencePhase "$1" \
    "$APP_ID.test/androidx.test.runner.AndroidJUnitRunner" > "$DIAG/persistence-phase$1.txt" 2>&1
  adb logcat -d -v threadtime > "$DIAG/persistence-phase$1-logcat.txt" 2>&1
  cat "$DIAG/persistence-phase$1.txt"
  grep -q '^OK (' "$DIAG/persistence-phase$1.txt" && grep -q "$3" "$DIAG/persistence-phase$1-logcat.txt"
}

if [ -z "$APP_APK" ] || [ -z "$TEST_APK" ]; then
  echo "FAIL: debug or androidTest APK not found; persistence not run" | tee -a "$PSUM"
  PSTATUS=1
else
  adb uninstall "$APP_ID" > /dev/null 2>&1
  adb uninstall "$APP_ID.test" > /dev/null 2>&1
  if adb install -t "$APP_APK" > "$DIAG/persistence-install.txt" 2>&1 && adb install -t "$TEST_APK" >> "$DIAG/persistence-install.txt" 2>&1; then
    if run_phase 1 phase1SelectArabicThroughUi PHASE1_DONE; then
      echo "- phase 1 (tap Arabic in the UI): PASS" >> "$PSUM"
      {
        echo "== before force-stop =="; adb shell pidof "$APP_ID" 2>&1
        adb shell am force-stop "$APP_ID" 2>&1
        echo "== after force-stop (empty means the process is gone) =="; adb shell pidof "$APP_ID" 2>&1
        echo "== system app locales =="; adb shell cmd locale get-app-locales "$APP_ID" 2>&1
      } > "$DIAG/persistence-kill.txt" 2>&1
      cat "$DIAG/persistence-kill.txt"
      if run_phase 2 phase2ArabicSurvivesProcessDeath PHASE2_OK; then
        echo "- phase 2 (new process, no tap, must be Arabic/RTL with Arabic selected): PASS" >> "$PSUM"
      else
        echo "- phase 2 (new process): **FAIL**, see persistence-phase2.txt and persistence-phase2-logcat.txt" >> "$PSUM"
        PSTATUS=1
      fi
    else
      echo "- phase 1 (tap Arabic in the UI): **FAIL**, see persistence-phase1.txt and persistence-phase1-logcat.txt" >> "$PSUM"
      PSTATUS=1
    fi
  else
    echo "- install failed, see persistence-install.txt" >> "$PSUM"
    PSTATUS=1
  fi
  adb uninstall "$APP_ID" > /dev/null 2>&1
  adb uninstall "$APP_ID.test" > /dev/null 2>&1
fi
cat "$PSUM"

# ---- The tasbeeh count across PROCESS DEATH ------------------------------------------------------------------
# Phase 1 counts on the screen and waits for the row in user.db; the process is force-stopped; phase 2 starts a new
# process and must show the same number. Same rule as above: OK from instrumentation AND the marker in logcat.
CSUM="$DIAG/tasbeeh-persistence-summary.md"
CSTATUS=1
echo "### Tasbeeh count across process death" > "$CSUM"

count_phase() { # $1 phase number, $2 test method, $3 marker expected in logcat
  adb logcat -c
  adb shell am instrument -w -e class "$COUNT_CLASS#$2" -e tasbeehPhase "$1" \
    "$APP_ID.test/androidx.test.runner.AndroidJUnitRunner" > "$DIAG/tasbeeh-phase$1.txt" 2>&1
  adb logcat -d -v threadtime > "$DIAG/tasbeeh-phase$1-logcat.txt" 2>&1
  cat "$DIAG/tasbeeh-phase$1.txt"
  grep -q '^OK (' "$DIAG/tasbeeh-phase$1.txt" && grep -q "$3" "$DIAG/tasbeeh-phase$1-logcat.txt"
}

if [ -n "$APP_APK" ] && [ -n "$TEST_APK" ] \
  && adb install -t "$APP_APK" > "$DIAG/tasbeeh-install.txt" 2>&1 \
  && adb install -t "$TEST_APK" >> "$DIAG/tasbeeh-install.txt" 2>&1; then
  if count_phase 1 phase1CountOnScreen COUNT_PHASE1_DONE; then
    adb shell am force-stop "$APP_ID"
    echo "pid after force-stop (empty means gone): $(adb shell pidof "$APP_ID")" > "$DIAG/tasbeeh-kill.txt"
    count_phase 2 phase2CountSurvivesProcessDeath COUNT_PHASE2_OK && CSTATUS=0
  fi
fi
adb uninstall "$APP_ID" > /dev/null 2>&1
adb uninstall "$APP_ID.test" > /dev/null 2>&1
if [ "$CSTATUS" -eq 0 ]; then
  echo "- count survived process death: PASS" >> "$CSUM"
else
  echo "- **FAIL**, see tasbeeh-phase*.txt and tasbeeh-phase*-logcat.txt" >> "$CSUM"
fi
cat "$CSUM"

# ---- Font specimen screenshots rendered by Android (decision B3) ---------------------------------------------
# The display is set to 1080x2412 at 480 dpi (360 dp wide) to be close to a phone. It is still an emulator: the
# test phone's screen, system font settings and vendor rendering are not reproduced.
SHOTS="$DIAG/specimen"
SSTATUS=1
mkdir -p "$SHOTS"
adb shell wm size 1080x2412
adb shell wm density 480
if [ -n "$APP_APK" ] && [ -n "$TEST_APK" ] \
  && adb install -t "$APP_APK" > "$DIAG/specimen-install.txt" 2>&1 \
  && adb install -t "$TEST_APK" >> "$DIAG/specimen-install.txt" 2>&1; then
  adb shell am instrument -w -e class "$SHOT_CLASS" -e specimenCapture true \
    "$APP_ID.test/androidx.test.runner.AndroidJUnitRunner" > "$DIAG/specimen-instrument.txt" 2>&1
  cat "$DIAG/specimen-instrument.txt"
  # exec-out keeps the bytes unchanged; run-as reads the debug app's private folder without any permission.
  for name in $(adb exec-out run-as "$APP_ID" ls files/specimen 2>/dev/null | tr -d '\r'); do
    case "$name" in
      *.png) adb exec-out run-as "$APP_ID" cat "files/specimen/$name" > "$SHOTS/$name" ;;
    esac
  done
  if grep -q '^OK (' "$DIAG/specimen-instrument.txt" \
    && [ -s "$SHOTS/specimen-ar-1.png" ] && [ -s "$SHOTS/specimen-en-1.png" ]; then
    SSTATUS=0
  fi
fi
adb shell wm size reset
adb shell wm density reset
adb uninstall "$APP_ID" > /dev/null 2>&1
adb uninstall "$APP_ID.test" > /dev/null 2>&1
if [ "$SSTATUS" -eq 0 ]; then
  echo "specimen screenshots: PASS"; ls -l "$SHOTS"
else
  echo "specimen screenshots: FAIL, see specimen-instrument.txt and specimen-install.txt"
fi

[ "$STATUS" -ne 0 ] && exit "$STATUS"
[ "$PSTATUS" -ne 0 ] && exit "$PSTATUS"
[ "$CSTATUS" -ne 0 ] && exit "$CSTATUS"
exit "$SSTATUS"
