#!/bin/sh
# Runs the instrumented tests on the booted emulator and keeps the log for annotation on failure.
# Usage: ci_emulator_test.sh <logfile>
LOG="$1"
adb shell getprop ro.build.version.sdk
gradle --no-daemon --console=plain :app:connectedDebugAndroidTest > "$LOG" 2>&1
STATUS=$?
tail -n 40 "$LOG"
exit $STATUS
