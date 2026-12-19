# 0009 - API 34 instrumented language-switch test failure (run 49781269153)

Status (2026-12-18): **RESOLVED for the automated test.** Update D passed on API 26 and API 34 (run 50296528089, see Update 2026-12-18 (e) at the end). Earlier statuses and the sections below are kept as written (history); where they say "not run" they describe the time they were written. This record separates facts, hypothesis and the change made. Priority: below 0005 and 0006.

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

## Update 2026-12-16 (b): evidence from run 49786279677 (commit 0c085b2) and analysis

### Facts (from the API 34 diagnostic output supplied by the owner; check-run conclusions read via public API: API 26 success, API 34 failure)
```
awaitSystemLocale(ar): polls=0 elapsedMs=6 systemLocales='ar'
arabic: sdk=34 locales=ar,en-US layoutDirection=1 appName='رفيق' appCompat=ar
awaitSystemLocale(en): polls=200 elapsedMs=10493 systemLocales='ar'
ComparisonFailure: system app locale after switchTo(en) expected:<[en]> but was:<[ar]>
```
- Arabic works immediately on API 34 (system, AppCompat and resources agree). Switching to English never reaches the system `LocaleManager` (10.5 s). The English UI assertions were never reached, so the English UI on API 34 is **unknown**.
- The race hypothesis of the first section is **refuted**: `polls=0` for Arabic, and 200 polls without change for English.

### Hypotheses examined
1. **`en` vs `en-US` / generated LocaleConfig - not supported by evidence.** Android's `LocaleManagerService.setApplicationLocales` (android-14.0.0_r1, read from the AOSP mirror) calls `updater.setLocales(...).commit()` and does not validate the requested locales against the app's LocaleConfig; `PackageConfigPersister.updateFromImpl` compares `LocaleList` values only. Arabic works with the same generated LocaleConfig. I could not build or inspect the APK here, so the real generated LocaleConfig is **unverified**; CI now prints it (step "Inspect generated LocaleConfig and APK locales" in the build job summary). No change was made to `unqualifiedResLocale` or the tags.
2. **No live activity delegate when the switch was issued - probable.** In androidx AppCompat, on API 33+ `AppCompatDelegate.setApplicationLocales` obtains the system `LocaleManager` from `getLocaleManagerForApplication()`, which iterates the *active activity delegates* and returns `null` when none exists; in that case the call silently does nothing (source: `androidx-main` `AppCompatDelegate.java`, read 2026-12-16; **not** checked against the exact 1.7.1 tag). The old test issued `switchTo("en")` after the inner `ActivityScenario` (Arabic) had been closed. That matches the log: AppCompat/LocaleManager stayed `ar`. On API 26 AppCompat stores the request in-process, so the same sequence worked. The old test's `@After` also relied on `AppCompatDelegate` with no live activity, which on API 33+ cannot reset the system locale (state can leak between runs).
   **This is inference from source plus the log; the old log did not record whether an activity was alive.**

### Why this is a test-design defect, not a product defect (provisional)
The product switches the language from `ShellScreen` inside a live `MainActivity`, so a delegate is always active at that moment. `LanguageSwitcher.apply` is unchanged.

### Changes made
- `LanguageSwitchInstrumentedTest` rewritten (assertions on language, layout direction, app label and, on API 33+, the system `LocaleManager` are all kept, plus AppCompat):
  - the switch is issued from the live activity (`scenario.onActivity`), like the UI;
  - Arabic, English, a freshly launched activity while the first is alive, and Arabic again (round trip) are all asserted on the same targets;
  - the wait is on a condition (live activity reports the expected language), bounded to 10 s, with polls/elapsed logged; no fixed sleep;
  - before/after each switch one log line (tag `RafiqLangTest`) shows: SDK, requested tag, AppCompat locales, system LocaleManager locales, activity resource locales, layout direction, app label, and the number of live activities per lifecycle stage (this is what confirms or refutes hypothesis 2);
  - `@Before`/`@After` reset the system locale directly through `LocaleManager` (API 33+) and AppCompat, independent of a live activity, so runs cannot contaminate each other. There is no persisted preference besides the AppCompat/system store.
- CI build job prints the generated LocaleConfig, the merged-manifest `localeConfig` reference and the APK's resource configurations to the job summary.

### What would refute this
If API 34 still fails, the log lines show the exact state per step; hypothesis 2 is then wrong or incomplete, and a product-level cause (for example a persisted locale or a conflicting call) must be investigated from those lines.

### Status
Fix: **written, not compiled, not run**. Verification requires a CI run in which API 26 and API 34 both pass and the JUnit summary lists the test. Until then A-0.2 stays NOT MET.

## Update 2026-12-16 (d): run 49790499545 (commit 8677d4f, Update C) - the locale switch works; the new test failed on a destroyed activity

### What Update C proved (log lines supplied by the owner, both targets)
- **API 26 and API 34:** Arabic then English both switch correctly. API 34: AppCompat and the system `LocaleManager` agree (`ar` -> `en`); resources `en,en-US`, layout direction 0 (LTR), label `Rafiq`; a fresh activity also starts in English. So the original API 34 failure (system locale stuck on `ar`) is explained and gone: the old test issued the English switch with no live activity (0009 section b). Production code was not changed and no product bug is indicated. `en` vs `en-US` is **not** a problem.

### New failure (both targets, same exception)
`java.lang.NullPointerException: Cannot run onActivity since Activity has been destroyed already` (`ActivityScenario.onActivity`), after the fresh-activity step and before the final Arabic-again switch was logged.
- **Cause (strongly supported by the logs, exact framework mechanism not read from source):** the test used the first `ActivityScenario` for the final switch (`switchFromActivity(scenario, ARABIC)`) after it had launched and closed a second `ActivityScenario` (`fresh.use { }`). The first scenario's activity had been destroyed by then, so `scenario.onActivity` threw. This is a test lifecycle defect, not an app defect. (`ActivityScenario.launch` of a second instance and its `close()` - the test cannot rely on the first scenario afterwards.)

### Fix (test only; no dependency or product change)
`LanguageSwitchInstrumentedTest` rewritten around lifecycle-safe access:
- One authoritative lookup: `ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(Stage.RESUMED)`, called only on the main thread (`runOnMainSync`), filtered to `MainActivity` of the app's package. An Activity reference never leaves the main-thread block; only an immutable `Snapshot` (identity hash, language, locales, direction, label, AppCompat, system locale) is returned.
- `switchFromResumedActivity(choice)` calls the product path `LanguageSwitcher.apply(choice)` from the resumed activity; no `ActivityScenario` handle is used for switching or snapshots.
- `awaitResumed`: bounded polling, monotonic deadline, 50 ms interval, returns only a snapshot taken from a resumed activity that satisfies the condition; on timeout it throws with the last observation labelled "not a result". Exceptions are not swallowed (`runCatching` + `getOrThrow`; no broad catch-and-retry).
- A single `ActivityScenario` only starts and keeps the app alive; the genuinely new instance comes from `scenario.recreate()` and the test asserts that its identity is not in the set of identities observed before (`seenIdentities`) and that it displays English/LTR. A second scenario is no longer launched.
- Sequence: reset -> launch -> record initial identity -> Arabic (ar, RTL, `رفيق`, AppCompat, system on 33+) -> English (en, LTR, `Rafiq`, AppCompat, system) -> recreate and fresh-instance proof (English/LTR) -> Arabic again (all assertions) -> `@After` reset.
- `@Before`/`@After` reset through `LocaleManager` (33+) and AppCompat with no activity or scenario; a failing cleanup is logged and does not mask the test failure.
- Identity uses `System.identityHashCode`; a hash collision could only cause a false failure, never a false pass.

### Status
Written, **not compiled and not run** (no Android SDK here). Verification requires a CI run with both emulator jobs green and the JUnit summary listing the test; then record the `RafiqLangTest` lines (identities initial/arabic/english/fresh) here. A-0.2 stays NOT MET until then, and also needs the manual Honor X7b check.

## Update 2026-12-18 (e): run 50296528089 (commit b505556, Update D) - green on both targets; independent audit

### Evidence read (2026-12-18, live repository HEAD = b505556, byte-identical to the uploaded snapshot)
- Run [50296528089](https://github.com/Shahbour2000/rafiq-app/actions/runs/50296528089), event push, created 2026-12-18T12:35:56Z. Job conclusions (from `gh run view`): repository checks **success**; build and unit tests **success**; language switch on API 26 **success**; language switch on API 34 **success**.
- Both emulator jobs log (job log, step "Run ReactiveCircus/android-emulator-runner" and "Test summary and annotations"): `1 test(s) executed, 0 failed, 0 skipped` and `PASS LanguageSwitchInstrumentedTest#switchesToArabicWithRightToLeftLayoutAndBackToEnglish`, JUnit file `TEST-test(AVD) - 8.0.0.xml` (API 26) and `TEST-test(AVD) - 14.xml` (API 34). So the test was executed, not skipped, on Android 8.0.0 and Android 14 emulators (`google_apis`, `x86_64`).
- NOT read: the `emulator-diagnostics-api-26/34` artifacts (present, not expired; download blocked by this session's network settings). The `RafiqLangTest` logcat lines (polls/elapsed, identities per step) are therefore unverified by me. The pass itself does not depend on them.

### What the passing test proves (by reading the code, not only the result)
Starting from the system language, on each API: the product call `LanguageSwitcher.apply` issued from a RESUMED `MainActivity` yields (a) an activity whose resource locale is `ar`, layout direction RTL, `app_name` "رفيق", AppCompat locales `ar` (and the system `LocaleManager` `ar` on API 33+); (b) after switching to English the same with `en`, LTR, "Rafiq"; (c) after `ActivityScenario.recreate()` a RESUMED activity instance not seen before that is still English/LTR; (d) a switch back to Arabic from that new instance works.

### Audit findings (none is a verified defect; no code change made)
Correct as designed:
1. `ActivityLifecycleMonitorRegistry.getActivitiesInStage` is only called inside `runOnMainSync` (the registry is main-thread only); `onMain` rethrows via `runCatching(...).getOrThrow()`, so assertion failures are not swallowed.
2. Activity references never escape the main-thread block; only the immutable `Snapshot` does, so stale-reference bugs of Update C cannot recur.
3. Polling uses a monotonic `System.nanoTime()` deadline (10 s, 50 ms interval); a timeout fails with the last observation labelled "not a result", never returns a stale snapshot.
4. The "fresh instance" proof is sound in the safe direction: `identityHashCode` is not guaranteed unique, but a collision can only turn a pass into a failure, never the reverse. Stale instances are in `seenBefore` because each was snapshotted while resumed.
5. Cleanup does not touch the closed scenario and logs (does not mask) a cleanup failure.
6. Production `LanguageSwitcher` uses `AppCompatDelegate.setApplicationLocales` with the host `AppCompatActivity`, empty list for "system", and the manifest declares `AppLocalesMetadataHolderService` (`enabled=false`, `autoStoreLocales=true`) as the official docs require for API 26-32; `generateDebugLocaleConfig` ran in CI (API 33+ per-app locale). This matches plan 5 and 0005 R11.

Coverage gaps and risks (documented, not fixed - fixing needs scope or dependency decisions):
- G1. **UI wiring is untested.** The test calls `LanguageSwitcher.apply` directly; a wrong mapping in `ShellScreen` (e.g. the Arabic radio applying English) would pass CI. Covered only by the manual S2/S3. Closing it would need a Compose UI test (`ui-test-junit4`, a new androidTest dependency) - not added without an owner/plan decision.
- G2. **Persistence is untested** (stated in the test's header). S5/S6 are manual. The Honor X7b is Android 14, which exercises only the system `LocaleManager` store; the AppCompat `autoStoreLocales` store used on API 26-32 is exercised only by S5/S6 on the **Android 8 emulator** (required by `EXECUTION_GUIDE` 11-f, matrix S1-S7 on both targets). Do not close A-0.2 on the X7b alone.
- G3. Layout direction is read from `Configuration.layoutDirection`, not from the window's decor view or rendered Compose text; it is a configuration-level proxy for "displayed language".
- G4. One passing run per API gives no flakiness estimate. Recommendation: re-run the workflow a few times; treat a single intermittent failure as evidence, not noise.
- G5. On API 26-32 the `@Before`/`@After` reset goes through `AppCompatDelegate` with no live activity, which per the androidx-main source (I did not check the 1.7.1 tag) only updates the in-memory request; the persisted copy is rewritten when a later delegate syncs. Harmless today (fresh emulator per CI job, single test); revisit if more instrumented tests are added.
- G6. Emulator results are not physical-device results; nothing here establishes behavior on MagicOS.

### Status
Automated part of A-0.2: **verified on Android 8.0.0 and Android 14 emulators (run 50296528089)**. A-0.2 as a whole: **NOT MET** until the manual matrix (S1-S7, including S5/S6) is recorded on the Honor X7b and on an Android 8 emulator.

## Update 2026-12-18 (f): closing gaps G1, G2, G3 in code (WRITTEN, NOT COMPILED, NOT RUN)

Base: `main` 07bde59 (after PR #1 and #2 by another session; CI run 50327002822 green on API 26, 34, 35 + lint). `ShellScreen` is now state-hoisted (`selected`, `onSelectLanguage`) and `MainActivity.Root` passes `LanguageSwitcher.current()` (read on every composition) and `LanguageSwitcher::apply`. That removes the old `remember { }` stale-selection risk and is covered by the new test, which drives the real `MainActivity`.

### Decision: how to test the user flow
| Option | Verdict |
| --- | --- |
| Espresso | cannot see Compose nodes |
| UiAutomator | new dependency, coordinates/text over accessibility, no Compose synchronisation |
| `createComposeRule` on `ShellScreen` with a fake callback | tests only the mapping; needs `ui-test-manifest` in debug; does not test `MainActivity` wiring, recreation or the real locale |
| **`createAndroidComposeRule<MainActivity>()` + `ui-test-junit4`** | **chosen**: real activity, real `LanguageSwitcher`, real recreation; one androidTest-only dependency whose version is fixed by the Compose BOM already in use (no new version pin) |
Maintenance/compatibility of `ui-test-junit4` was **not checked against release notes** (no network to them); it ships in the same BOM as the Compose libraries the app already uses. The dependency must be in place before `deps-verification` is run (the metadata must include it).

### What was added
1. `LanguageSelectionUiTest`: from a clean system state taps Arabic, English, Arabic, then "System default" (in Arabic). After each tap it waits for the localized title, asserts the tapped option is selected, and asserts the resumed activity's resource language, app label, configuration direction, **window decor-view direction** (G3) and the stored override ("" for system, the tag otherwise). A wrong mapping fails on the title wait; a stale selection fails on `assertIsSelected`. The reset rule runs *before* the activity launches (a reset with a live activity would recreate it mid-test).
2. `LanguagePersistenceInstrumentedTest` + a new block in `tools/ci_emulator_test.sh` (G2): clean `adb install`; phase 1 taps Arabic in the UI; `adb shell am force-stop`; the script records `pidof` before/after; phase 2 is a NEW instrumentation process that must be Arabic/RTL with Arabic selected without any tap. Each phase counts only if instrumentation printed `OK (` **and** its logcat marker (`PHASE1_DONE`/`PHASE2_OK`) exists, so a skipped phase cannot pass. The Gradle run excludes the class (`notClass`), and the tests also skip themselves without `-e persistencePhase`. Control flow of the script was dry-run with stub `adb`/`gradle` (pass, skipped-phase, Gradle-failure scenarios); it has **not** run against an emulator.
3. `LanguageTestSupport`: shared main-thread-safe observation helpers. The verified `LanguageSwitchInstrumentedTest` was deliberately left untouched (duplication of ~30 lines is cheaper than risking the one test with green evidence).

### Known limits and assumptions (not hidden)
- Nothing here was compiled. Likeliest failure classes: a Compose-test API/BOM mismatch, `waitUntil` behaviour while the activity is recreated, an assertion on `decorView.layoutDirection`. Treat the first CI run as the compile and the shakedown; fix the test or the code per the log, never by weakening an assertion.
- The persistence flush uses a bounded 3 s wait because AppCompat (API 26-32) exposes no flush; if phase 2 fails only on API 26, check this first (it would also mean a user killing the app within 3 s of tapping can lose the choice).
- Assumes English system language on the emulators (asserted with a message).
- These are emulator results. They do not replace the manual S5/S6/S7 on the Honor X7b, nor S6 (reboot) anywhere. See `docs/MANUAL_LANGUAGE_VERIFICATION.md`.
- API 35 is now in the matrix; `enableEdgeToEdge()` does not change what these tests assert, but that is untested until CI runs.

## Update 2026-12-19 (g): the tests of (f) still have never run
Run [50383112683](https://github.com/Shahbour2000/rafiq-app/actions/runs/50383112683) (28dc936) started no jobs: `ci.yml` contained merge-conflict markers (lines 204-207). Nothing in update (f) was compiled or executed by it, so every statement in (f) about the new tests is still unverified. The break is fixed in delivery (ز); the next green or red run on a commit containing that fix is the first real evidence about the tests. Compose test API names/signatures used by (f) were not checked against the BOM from an authoritative source in this session (the source fetches were refused/failed).
