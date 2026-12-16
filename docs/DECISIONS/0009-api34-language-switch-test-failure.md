# 0009 - API 34 instrumented language-switch test failure (run 49781269153)

Status: **root cause NOT yet known.** This record separates facts, hypothesis and the change made. Priority: below 0005 and 0006.

## Facts (verified 2026-12-16)
- Run 49781269153, commit `4045407005ec28f12e54feb8e8c0072b57a08c70`. Check-run conclusions read from the public API: repository checks **success**; build and unit tests **success**; language switch on API 26 **success**; language switch on API 34 **failure** (task `:app:connectedDebugAndroidTest`, "There were failing tests").
- The public annotations (12) of the API 34 job contain only Gradle task lines and the generic failure. They do **not** contain the failing test name, the assertion or expected/actual values. The step logs need authentication; I did not read them (job-level and annotation-level evidence only).
- The test is one method, `LanguageSwitchInstrumentedTest.switchesToArabicWithRightToLeftLayoutAndBackToEnglish`, with 6 assertions (language, layout direction, app name; Arabic then English).
- Why the old output was blind: `ci_emulator_test.sh` kept only the tail of the Gradle log and no JUnit XML, logcat or device state was preserved; assertion messages contained no actual state.

## Hypothesis (unproven)
From API 33, `AppCompatDelegate.setApplicationLocales` delegates to the system `LocaleManager`, which applies the locale asynchronously. `waitForIdleSync()` waits for the app's main thread, not for system_server. An activity launched immediately after the switch may therefore still get the previous locale on API 34, while on API 26 AppCompat applies the locale in-process, synchronously. Other causes (resource configuration for Android 14, the AppCompat service storing locales, emulator image state, a real application bug) are **not excluded**.

## Changes made
1. **Diagnostics (decisive for the next run):**
   - `tools/ci_emulator_test.sh` keeps the Gradle log, JUnit XML and HTML reports, full logcat, `adb` state before/after, device properties and the system app locale in `emulator-diagnostics/`.
   - `tools/ci_junit_summary.py` writes the executed tests and each failure's assertion text to the job summary and as annotations (2 new unit tests).
   - `ci.yml` uploads `emulator-diagnostics-api-<N>` as an artifact **always** (also on failure), both targets still run (no skip).
   - The test's assertions carry a message with the actual locales, layout direction, app name and AppCompat state, and the same line goes to logcat (tag `RafiqLangTest`). Assertion logic and expected values are unchanged.
2. **Synchronisation test hook (on API 33+ only):** after the switch the test waits for a *condition* - the system `LocaleManager` reports the requested locale - with a 10 s bound, logs `polls` and `elapsedMs`, and fails with those numbers if the condition is never met. It is not a fixed sleep. `polls=0` on API 34 in the next logcat would refute the hypothesis; `polls>0` would confirm the race.

## What the next run must show
- Both emulator jobs execute (neither skipped) and the summary lists `LanguageSwitchInstrumentedTest#...` for each.
- If API 34 passes: record `polls`/`elapsedMs` from `logcat.txt` here as the evidence for the cause.
- If it fails: the summary/annotation holds the exact assertion; this record is updated and the cause fixed (application, test or infrastructure) accordingly. The test is never disabled or weakened.
Status of A-0.2 stays **NOT MET** until both targets pass.
