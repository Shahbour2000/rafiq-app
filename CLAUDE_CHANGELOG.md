# CLAUDE_CHANGELOG

What changed in this repository and why, written for the Claude session that develops Rafiq. Read the newest
entry first, then the open decisions at the end of it, before you touch anything.

How to use this file:

- Newest entry at the top, dated `YYYY-MM-DD`, one entry per branch or delivery.
- Each entry says what changed, why, which files, what it replaced, and what is still open.
- "Verified" means these were actually run on the branch: `python3 -m unittest discover -s tools/tests` and the
  six `tools/check_*.py` scripts. No entry claims a Gradle build, a lint run or a device test unless it names the
  CI run it came from.
- An open decision is a decision nobody has made yet. Do not close one by guessing: ask the owner, or leave it.
- `docs/CHANGES.md` stays the delivery log in Arabic. This file is the code log in English. Do not merge them.

---

## 2027-01-02: exact alarms (B22)

- `SCHEDULE_EXACT_ALARM` (0069), replacing the `USE_EXACT_ALARM` option of 0007. The allowlist in `check_manifest.py` grows to six.
- `ReminderScheduler` arms the inexact alarm as before (request code 0) and, where allowed, an exact one (request code 1). The grant broadcast re-arms.
- `reminderNotice` (domain) picks the one line the Reminders screen shows: notifications off, or reminders may be late. One new string, for the owner to word.
- Run here: the domain tests, the tool tests and the repository checks. The app code and its device tests have not been compiled or run: there is no Android SDK here.

## 2027-01-02: design personas

- `personas.yml` (new, by hand only) and `tools/personas.py` (0068): ar-1, ar-2 and en-2 on a 320 dp API 34 emulator; screenshots, logcat and JUnit XML in one artifact, `personas-report`.
- The language is the app's own (`cmd locale set-app-locales`), not the system's. The personas APK carries the synthetic fixture `content.db`, because there is no reviewed text and so no Library.
- Green means every screen opened and nothing crashed. The layout is judged from the screenshots. A failed persona leaves the run green, with a warning and the report.
- Run here: the tool tests and the repository checks. The workflow itself has never run.

## 2027-01-02: retention folds, then deletes

- Item 7 of `docs/CLAUDE_FIX_LIST_2027-01-01.md` (0067): `Retention.kt` (domain) says what is old and how it folds, `RoomRetention.kt` folds and deletes, `ReminderScheduler` runs it at the end of each wake.
- `user.db` goes from version 6 to 7; the migration only adds `reminder_history` and `tasbeeh_total`. `core/data/schemas` needs version 7 from the CI artifact when it is committed.
- Run here: the domain tests (269), the tool tests and the repository checks. The data, app and device code, the migration test included, has not been built or run: there is no Android SDK here.
- Still open: `completion` and `schedule_override` are A1 too and still grow; see "Not covered" in 0067.

## 2027-01-02: the essential reminders stay P1

- Item 1 of `docs/CLAUDE_FIX_LIST_2027-01-01.md`, decided by the owner (0066): essential P1, smart P2 and P3, and the cadence rule judges the smart ones only.
- The rule already counted P2 and P3 only, so no behaviour changed: comments and one local name in `Cadence.kt`, the comment on `PriorityClass`, and a test that ignored essential reminders never lower the level.
- Run here: the domain tests (262), the tool tests and the repository checks. No app code changed.
- Still open: nothing registers a smart reminder yet. Before something does: the AI's allowance of three a day (0013) counts P4 and P5 only, so a smart P2 or P3 reminder would fall outside it.

## 2027-01-02: the release key, and the release workflow that uses it

The owner approved a private release key (decision 0065). Nothing about the app's code, its version or its data
changed: this is signing and the build around it.

- `.github/workflows/release.yml` (new): the only workflow that reads repository secrets, and the only one that
  must never run on a pull request. Started by hand or by a `v*` tag; builds `assembleRelease` with the owner's key,
  refuses the APK unless `apksigner` shows the expected certificate, scans it for secrets and permissions, keeps it
  as `rafiq-release-apk` for 90 days, and deletes the key file at the end of the job.
- `app/build.gradle.kts`: a `rafiqRelease` signing config created only when `RAFIQ_RELEASE_STORE_FILE` is set, and
  the `release` build type takes it when it exists. A machine without those variables still builds an unsigned
  release APK. Minification and the keep rules are untouched.
- `tools/check_workflows.py`: the blanket "no `secrets.` in any workflow" rule (0005 R6) now has exactly one
  exception, `release.yml`, and that file is refused if it ever declares `pull_request` or `pull_request_target`.
  Two tests in `tools/tests/test_checks.py` hold both halves.
- `docs/DECISIONS/0065-release-signing.md` and `docs/RELEASE_SIGNING.md`: what the key is, where it lives, how a
  release is built, and the one uninstall the owner has to do to move from the debug APK to the release one.

Run here: `python3 -m unittest discover -s tools/tests` (213, OK) and the eleven `tools/check_*.py` scripts (all
clean; `check_room_schema.py` needs a Gradle build). No Android SDK here, so the first run of the release workflow
is its first compile.

## 2027-01-02: request codes of the notification actions

- Item 9 of `docs/CLAUDE_FIX_LIST_2027-01-01.md`: checked, no defect. The shared request code stays, with a comment in `ReminderNotifications.kt` saying why (0064).
- Run here: the tool tests and the repository checks. The app code has not been built: there is no Android SDK here.

## 2027-01-02: tests for the Android glue

- Item 6 of `docs/CLAUDE_FIX_LIST_2027-01-01.md`: instrumented tests for `ReminderScheduler` (fake alarm), `MainActivity` routing, `FloatingCounterService`, `CounterTileService`, `DragToMoveLayout` (0063).
- `ReminderScheduler.kt` changed only to take its stores, alarm and install time as arguments.
- Run here: the tool tests and the repository checks. Neither the app change nor the new tests have been compiled or run: there is no Android SDK here. The CI emulators are their first run.
- The tile and overlay tests depend on `cmd statusbar` and `appops` on the emulator images; if one of them fails only there, look at the test before the app.

## 2027-01-02: prayer times kept ahead

- Item 5 of `docs/CLAUDE_FIX_LIST_2027-01-01.md`: 30 days of prayer times in `user.db` (`PrayerCache.kt`, table `prayer_times`, 0062). The calculation is unchanged.
- `user.db` goes from version 5 to 6; the migration only adds the table. `core/data/schemas` needs version 6 from the CI artifact when it is committed.
- Run here: the domain tests (261), the tool tests and the repository checks. The data, app and device code, the migration test included, has not been built or run: there is no Android SDK here.
- Still open: no schedule is anchored to a prayer yet. Removing the place only marks its `prayer_settings` row, so the coordinates stay there (0062, "Not covered").

## 2027-01-02: the prayer-time screen, first part

- Item 4 of `docs/CLAUDE_FIX_LIST_2027-01-01.md`: place (typed coordinates), method and Asr are saved and the day's times shown (0061). The owner's side asked for this screen, ahead of the design (0028).
- Run here: the domain tests (252), the tool tests and the repository checks. The app and device tests have not been built or run: there is no Android SDK here.
- Still open: no schedule is anchored to a prayer yet, so no reminder uses the times.

## 2027-01-02: no reminder lost in silence

- Item 3 of `docs/CLAUDE_FIX_LIST_2027-01-01.md`: P1 no longer expires (`ReminderWake.kt`, `Snooze.kt`); what did not arrive is listed on the reminders screen (0060).
- Run here: the domain tests (246), the tool tests and the repository checks. The app code has not been built or run: there is no Android SDK here.
- Still open: item 1 of that list also decides this one. Every essential reminder is P1 today; if they become P3 they expire after the hour again, and only the list says so. B22 and T13 are untouched.

## 2027-01-02: a stored cadence level out of range

- Item 2 of `docs/CLAUDE_FIX_LIST_2027-01-01.md`: `essentialOccasions` coerces the level to 0..2, so a bad row no longer stops every reminder. Test in `CadenceTest.kt`.
- Run here: the domain tests (238), the tool tests and the repository checks.
- Still open: item 1 of that list. The rule that now runs after each wake counts P2 and P3 only, and the essential reminders are stored as P1, so it moves nothing until the owner answers.

## 2027-01-01: owner-side fixes outside the plan's items, and a fix list for this session

Four small defects the owner asked Instinct to fix itself, because they are not part of any plan item Claude owns.
Nothing in the reminder, prayer or cadence logic was touched.

- `app/build.gradle.kts:75`: `versionName` was still `0.0.0-phase0`, so every APK since Phase 0 called itself Phase 0
  in Settings. It is now `0.2.0-phase2`. `versionCode` stays 1 and the debug key is unchanged, so a new APK still
  installs over the last one.
- `docs/STATUS.md:7`: the "Last verified" line still named 2026-12-26 and `625bc95` while items 26 to 34 had
  landed. It now names 2027-01-01 and `b5783c5`, the CI run that proves it, and says plainly that nothing after
  2026-12-26 has been on the owner's phone.
- `core/domain/src/main/kotlin/com/rafiq/app/core/domain/schedule/QuietHoursSetting.kt:21-32`: turning quiet hours
  off did nothing when the two times were equal, because the empty-span guard returned first. Turning them off now
  always takes effect; the guard applies only to an "on" span. New test
  `turningThemOffWorksEvenWhenBothTimesAreTheSame` in `QuietHoursSettingTest.kt`.
- `app/src/main/java/com/rafiq/app/RemindersScreen.kt` (`TimeButton`) and `app/src/main/res/values/strings.xml`
  (`time_format_24`, `time_format_12`, both `translatable="false"`): a time on the reminders screen was always
  written in 24 hours while the picker beside it followed the phone's 12- or 24-hour setting. The two now agree,
  and the digits still follow the app language (0010).

New: `docs/CLAUDE_FIX_LIST_2027-01-01.md`. Everything the review found inside the plan's own items: the essential
occasions stored as P1 against a cadence rule that reads P2 and P3, the missing bounds on the stored level, the
one-hour window that drops a late reminder, the prayer engine that never runs because nothing stores a place, the
missing prayer-time cache, the untested Android glue, the missing retention job, the rest of plan 18 and 19.1, and
the single PendingIntent request code. Read it before touching any of them: one of them needs the owner's answer
first, and none of them was changed here.

Deliberately not changed:

- The notification channel's name: `ReminderNotifications.kt:44-46` already re-creates the channel with the current
  language on every post, and Android updates a channel's name from that call.
- The font specimen screen and its button on the shell: two instrumented tests reach it through that button
  (`AccessibleControlsTest.kt:110`, `SpecimenScreenshotTest.kt:61`), and the owner still needs it for the design
  decision he has not made (0028).
- The public debug key in `ci/debug.keystore`: changing it changes the signature of every future APK and breaks
  installing over the current one. That needs the owner's approval first.

Run here: `python3 -m unittest discover -s tools/tests` (211, OK) and the eleven `tools/check_*.py` scripts (all
clean; `check_room_schema.py` needs a Gradle build and was not run). There is no Android SDK here, so CI is the
first compile of the Kotlin change.

## 2027-01-01: the cadence rule runs

- `runCadence` in the domain and its tests; `ReminderScheduler.kt` calls it after each wake (0013, 0027, 0059).
- Run here: the domain tests (236), the tool tests and the repository checks. The Android call has not been built or run: there is no Android SDK here, so the CI run is its first build.

## 2027-01-01: a network security configuration

- `network_security_config.xml`, its rules in `check_manifest.py` and a device test (plan 15).
- Run here: the tool tests (211) and the repository checks. The APK and the device test have not been built or run: there is no Android SDK here, so the first CI run is their test.

## 2027-01-01: the Library in the accessibility walk

- `AccessibleControlsTest` walks the Library too; the fixture rule moved to `LibraryTestSupport.kt` (plan 16, 25). No app code changed.
- Run here: the repository checks. The tests have not been compiled or run: there is no Android SDK here, so the first CI run is their test.

## 2027-01-01: the screens at twice the font size

- Two more cases of `AccessibleControlsTest` (plan 16, 25). No app code changed.
- Run here: the repository checks. The test has not been compiled or run: there is no Android SDK here, so the first CI run is its test.

## 2027-01-01: a damaged user.db is copied first

- `keepDamagedCopy` in `core:domain`, `isSound` in `core:data`, used by `UserDatabase.open` (plan 22).
- Run here: the domain tests (232) and the repository checks. The Room module and the instrumented test have not been compiled or run: there is no Android SDK here, so the first CI run is their test.

## 2027-01-01: controls named and at least 48 dp

- `AccessibleControlsTest` (plan 16, 25); 48 dp height on the text buttons of reminders and the floating counter's dialog.
- Run here: the tool tests and the repository checks. The new test and the Compose change have not been compiled or run: there is no Android SDK here, so the first CI run is their test.

## 2027-01-01: network and permission rules

- `tools/check_network.py` and `check_manifest.py --apk` (plan 15), two CI steps.
- Run here: the tool tests (203) and the repository checks. `aapt2` is not available here, so the APK check ran only against a stand-in; the first CI run is its test on a real APK.

## 2027-01-01: the Room schema from CI

- CI rebuilds `core:data` without the cache, checks that no committed schema changed and uploads `core/data/schemas` as `room-schema` (`tools/check_room_schema.py`).
- Run here: the tool tests (186) and the repository checks. The Gradle step has not run: there is no Android SDK here, so the first CI run is its test.

## 2027-01-01: the string check covers XML, plurals and format values

- `tools/check_strings.py` (plan 25): hard-coded text in XML and the manifest, the plural forms per language, and equal format values in translations.
- Run here: the tool tests (180) and the repository checks. No app code changed.

## 2027-01-01: secret scan of the repository and the APK

- `tools/check_secrets.py` and two CI steps (plan 15, 25). Findings name the file, line and kind, never the value.
- Run here: the tool tests (171) and the repository checks; the scan passes on the repository. It has not run on a Rafiq APK: the first CI run does that.

## 2027-01-01: delivery figures readable on a phone

- A debuggable build writes the delivery figures of the last 14 days and the standby bucket to logcat, tag `RafiqDelivery` (plan 19.1, T13). No screen.
- Run here: the domain tests (228), the tool tests, the repository checks, and a type check of the reminder files against stubs. The Android build is CI's; the lines have not been seen on a phone.

## 2027-01-01: a restart is not ignoring a reminder

- A reminder shown before the phone restarted, with no answer, is `CLEARED` instead of `IGNORED` (plan 19.2). It is no evidence for the cadence rule and is not shown again.
- No migration, no new string. Checked here: the domain tests (226), the tool tests, the repository checks, and a type check of the reminder files against stubs. The Android build is CI's.

## 2026-12-31: daylight-saving days

- `LocalDateTime.instantIn`: a skipped time is the first minute after the gap (plan 19), replacing the reading of 0025.
- Fix: `QuietHours.endsAfter` could return a past instant in a repeated hour.
- `core/domain` only. Run here: its tests, the tool tests and the repository checks.

## 2026-12-31: a reminder shows the time it was due

- `setWhen` and `setShowWhen` on the notification (plan 19.1); `ReminderNotifications.build` split from `post` so a test can read the result without the permission.
- No migration, no new string, no new permission.
- Run here: the `core/domain` tests, the tool tests and the repository checks. Android code and the instrumented tests were not compiled or run.

## 2026-12-31: a tap on a reminder is recorded

- `ReminderOutcome.OPENED` and `ReminderRunner.opened`; the notification's tap carries its ids and times to `MainActivity`.
- Replaces the reading of 0039 that a tap records nothing, which left a tapped reminder counted as ignored (plan 19.2).
- No migration (the outcome is stored by name), no new string, no new permission.
- Run here: the `core/domain` tests, the tool tests and the repository checks. Android code was not compiled.

## 2026-12-31: occasion names on the reminder notification

- `Notification.occasions` in `core/domain`; returns from a snooze are ordered by class; `reminderText` gives the title and the list.
- Fix: the numbers on the snooze buttons go through `localizeDigits`.
- No migration, no new string, no new permission.
- Run here: the `core/domain` tests, the tool tests and the repository checks. Android code and the instrumented tests were not compiled or run.

## 2026-12-31: snooze on the reminder notification

- `ReminderRunner.snooze`, `snoozedReturns` (in `Snooze.kt`), `Notification.canSnooze`; "Later" and three times on the notification.
- `user.db` 4 to 5: `notification_log.snoozed_until`; `MIGRATION_4_5` and its instrumented test.
- No new permission, no new screen.
- Run here: the `core/domain` tests, the tool tests and the repository checks. Room, Android code and the instrumented tests were not compiled or run.

## 2026-12-31: quiet hours on the reminders screen

- `QuietHoursSetting` in `core/domain`; `lastQuietHours` in the settings store; a switch and two times on the reminders screen.
- No migration, no new permission.
- Run here: the `core/domain` tests, the tool tests and the repository checks. Android code was not compiled.

## 2026-12-31: stored place, quiet hours and cadence level

- `user.db` 3 to 4: `prayer_settings`, `quiet_hours`, `cadence`; `MIGRATION_3_4`; `ReminderSettingsStore` and its Room implementation; the scheduler reads them. Approved by the owner.
- No screen, no new string, no new permission.
- Run here: the `core/domain` tests, the tool tests and the repository checks. Room, Android code and the instrumented tests were not compiled.

## 2026-12-31: reminders screen and the notification permission

- Added `RemindersScreen.kt`, a Shell button and a destination; `EssentialReminders` in `core/domain`; `ScheduleStore.changedAt` so a schedule owes nothing from before it was last saved.
- `POST_NOTIFICATIONS` is asked for when a reminder is turned on. No new permission in the manifest, no migration.
- Run here: the `core/domain` tests, the tool tests and the repository checks. Android code was not compiled.

## 2026-12-31: alarm, receivers and notification

`ReminderScheduler`, `ReminderReceiver`, `ReminderNotifications` (app), `openReminderStores` and one shared `UserDatabase` instance (data). A wake now posts each item with its own planned time (domain), so an answer to one held by quiet hours finds its row. `docs/DECISIONS/0039`. No migration, permission or dependency. New user-visible strings: `reminder_channel`, `reminder_title`, `reminder_done`. Verified: core/domain tests with the Kotlin 2.0.21 compiler alone, the three app files type-checked against stubs of the Android APIs, Python tests, `tools/check_*.py`. Not verified: the Gradle build, lint, the instrumented tests, CI.

---

## 2026-12-31: tests that prayer-anchored reminders move correctly

`PrayerAnchoredReminderTest.kt` (domain, tests only): plan 18's acceptance test 3 on the real calculator. No app code, decision, migration, permission, dependency or user-visible string. Verified: core/domain tests with the Kotlin 2.0.21 compiler alone, Python tests, `tools/check_*.py`. Not verified: the Gradle build, CI.

---

## 2026-12-31: a check that there is no adhan in the build

`tools/check_no_adhan.py` and its tests, run by CI: no audio file, nothing that plays sound, no notification code in a prayer package. `docs/DECISIONS/0038`. No app code, migration, permission, dependency or user-visible string. Verified: Python tests, `tools/check_*.py`. Not verified: CI.

---

## 2026-12-30: occasion window of prayer-anchored reminders

`OccasionWindow.kt` (domain): until the next prayer starts; a caller-given length for the rest. `docs/DECISIONS/0037`. No migration, permission, dependency or user-visible string. Verified: core/domain tests with the Kotlin 2.0.21 compiler alone, Python tests, `tools/check_*.py`. Not verified: the Gradle build, CI.

---

## 2026-12-30: delivery figures from the log

`DeliveryReport.kt` (domain): per priority class, what was shown, what never arrived and how late. `docs/DECISIONS/0036`. No migration, permission, dependency or user-visible string. Verified: core/domain tests with the Kotlin 2.0.21 compiler alone, Python tests, `tools/check_*.py`. Not verified: the Gradle build, CI.

---

## 2026-12-30: a reminder's life in the log (`5d1169e`)

`ReminderRunner.kt` (domain) and `DropReason.NOT_DELIVERED`. `docs/DECISIONS/0035`. No migration, permission, dependency or user-visible string.

---

## 2026-12-30: heading over the sources (`ff96019`)

`library_sources_heading` is «المصادر» / "Sources", the owner's choice. `docs/DECISIONS/0020`.

---

## 2026-12-30: stored schedules, reminder permissions, moved times in quiet hours (`0c5a159`)

`user.db` version 3 (`schedule`, `schedule_override`, `MIGRATION_2_3`), `ScheduleStore` and its Room implementation; `RECEIVE_BOOT_COMPLETED` and `POST_NOTIFICATIONS` declared and allowed; a day moved by hand into quiet hours waits for their end and is marked `heldForQuiet`. `build_content.py` unchanged. `docs/DECISIONS/0034`; Phase 1 review list in `docs/reviews/PHASE1_TEXTS.md`. New user-visible string: `reminder_moved_for_quiet`. Verified: core/domain tests with the Kotlin 2.0.21 compiler alone, the store, DAO and entities type-checked against annotation stubs, the migration SQL against `UserSchema` in SQLite, Python tests, `tools/check_*.py`. Not verified: the Gradle build, Room's processing, lint, the instrumented tests, CI.

---

## 2026-12-30: what a wake does

`ReminderWake.kt`: from the schedules and the log, what to show, what to record and when to wake next; the same call for an alarm, a restart or a time-zone change. `DropReason.LATE` added. Proposed: `docs/DECISIONS/0033`. The owner's words of 2026-12-30 are in STATUS; the content rules are unchanged. New user-visible strings: none. No migration, permission or dependency. Verified: core/domain tests with the Kotlin 2.0.21 compiler alone, Python tests, `tools/check_*.py`. Not verified: the Gradle build, CI.

---

## 2026-12-29: manual changes to a day's reminder

Plan 19, rule 4, in the schedule engine: `DayOverride` skips a day or moves its time, and a moved time is class P1. `nextOccurrence` now takes the earliest candidate rather than the first by date, since a moved time can fall after the next day's own. Nothing stores the changes yet (needs a `user.db` migration, not approved). Proposed: `docs/DECISIONS/0032`. New user-visible strings: none. Verified: core/domain tests with the Kotlin compiler alone, Python tests, `tools/check_*.py`. Not verified: the Gradle build, CI.

---

## 2026-12-29: Adhan 0.0.6 instead of 0.0.7

The published 0.0.7 does not load on Java 17 (`deps-verification` run on branch `adhan-calculator`). 0.0.6 passes the same reference tests; it is wrong on a few days beside the 180th meridian (`docs/DECISIONS/0031`), pinned by a test. No toolchain change. New user-visible strings: none. Verified: core/domain tests against 0.0.6 and datetime 0.7.1 compiled from their tags. Not verified: the published jars, CI.

---

## 2026-12-29: Adhan vendored instead of a dependency

`adhan2` 0.0.7 and 0.0.6 both failed on Java 17 in CI. The 0.0.7 source is now vendored with its licence, its date types moved from `kotlinx-datetime` to `java.time`; no dependency is added. New user-visible strings: none. Verified: identical output to the unmodified 0.0.7 over 1,084,062 cases, core/domain tests, Python tests, `tools/check_*.py`. Not verified: the Gradle build, CI. The entry below describes the first delivery, with the dependency.

---

## 2026-12-29: prayer times on the Adhan library

`AdhanPrayerCalculator` over `adhan2:0.0.7` (brings `kotlinx-datetime`), with three corrections to the release and tests against seven published timetables: `docs/DECISIONS/0031` (proposed). New user-visible strings: none. The dependency needs new verification metadata (`deps-verification` workflow). Verified: core/domain tests with Kotlin 2.5.0 against the library compiled from its 0.0.7 tag, `tools/check_*.py`, Python tests. Not verified: the published jar, the Gradle build, CI.

---

## 2026-12-29: the prayer-time engine, first part

`core/domain/.../prayer/PrayerTimetable.kt`: settings, user corrections, and `PrayerTimes` over a `PrayerCalculator` that has no implementation yet. Adhan library check and what is left: `docs/DECISIONS/0031` (proposed). New user-visible strings: none. Verified: core/domain tests with a local Kotlin 2.0.21 compiler, `tools/check_*.py`. Not verified: the Gradle build, CI.

---

## 2026-12-29: a second source for Quran verses

`secondSourceKey` on text units and translations, required on approved `quran_ayah` rows and their approved translations; review record, not shipped (`docs/DECISIONS/0030`). Licence row `quranenc_rowwad`, pending. New user-visible strings: none shown (its attribution line cannot ship while pending). Verified: Python tests, `tools/check_*.py`. Not verified: CI.

---

## 2026-12-28: the notification log, and the owner's answers

From now on: no design or UI work (`docs/DECISIONS/0028`). `user.db` is version 2: `notification_log`, `MIGRATION_1_2` and a pre-migration copy (`docs/DECISIONS/0029`, proposed). `openTasbeehStore` now opens the database on first use, off the main thread. 0023 closed (QuranEnc; attribution in both places), 0024 approved. New user-visible strings: none. Verified: core/domain tests with a local Kotlin 2.0.21 compiler, Python tests, `tools/check_*.py`. Not verified: `core/data` and the instrumented tests have not been compiled or run.

---

## 2026-12-28: the cadence rule (Phase 2)

`cadenceOn` and `essentialOccasions` in `core/domain/.../schedule/Cadence.kt`, decision 0013. Events are passed in: nothing is stored, and the daily question has no event type, so it cannot be a signal. Readings: `docs/DECISIONS/0027` (proposed). `STATUS.md` records CI green up to `ea862ed`. New user-visible strings: none. Verified: core/domain tests with a local Kotlin 2.0.21 compiler, Python tests, `tools/check_*.py`. Not verified: the Gradle build, CI.

---

## 2026-12-28: merging, limits, quiet hours and snooze (Phase 2)

`planNotifications`, `occurrencesBetween` and `snoozedUntil` in `core/domain/.../schedule`; `Schedule` gains `occasionKey` and `catchUpAfterQuiet`. Defaults follow decision 0013, not the older numbers of plan 19. Readings: `docs/DECISIONS/0026` (proposed). `0025`: the owner said to continue. Nothing arms an alarm or shows a notification. New user-visible strings: none. Verified: core/domain tests with a local Kotlin 2.0.21 compiler, Python tests, `tools/check_*.py`. Not verified: the Gradle build, CI.

---

## 2026-12-28: the schedule engine (Phase 2 starts)

`core/domain/.../schedule`: schedules as data, `nextOccurrence` and `soonestOccurrences`, pure Kotlin with `java.time`. Prayer times are an interface; the prayer engine is not written. No alarm, notification, storage or permission. Readings and the phase-order question: `docs/DECISIONS/0025` (proposed). Also: 20 tracked `.pyc` files removed and ignored; CI results recorded in `STATUS.md`. New user-visible strings: none. Verified: core/domain tests with a local Kotlin 2.0.21 compiler, Python tests, `tools/check_*.py`. Not verified: the project's Gradle build, CI.

---

## 2026-12-28: the review states of plan 9 (Phase 1, content build tool)

`reviewStatus` is now `draft`, `in_review`, `approved`, `disputed`, `withdrawn` (was `pending`, `reviewed`, `rejected`); only `approved` ships. An approved row at revision 2 or later also needs `revisionReason` (plan 9, corrections). No content existed, so nothing to convert, and `content.db` is byte-identical for the library fixture. New user-visible strings: none. Verified: Python tests, `tools/check_*.py`. Not verified: CI.

---

## 2026-12-28: the review record (Phase 1, content build tool)

Plan 9 asks for the reviewer's name, date and revision on every approval and for the build to refuse an item without them; the tool had no such fields. It now does, for texts, translations and context links, plus a note on general links. `content.db` is unchanged. Also, from review of `d86f677`: `build()` takes `omit_empty` and decides itself, so the content is processed once. Verified: Python tests, `tools/check_*.py`. Not verified: CI.

---

## 2026-12-28: the Android build makes content.db (Phase 1, Library)

A Gradle task per variant runs `tools/build_content.py --omit-empty` on `content/` and adds the database to the assets (`docs/DECISIONS/0024`, proposed). Building now needs Python 3 with `jsonschema` 4.26.0; the build and dependency-verification workflows install it. No text is reviewed, so the APK is unchanged. Verified: Python tests, `tools/check_*.py`, and the task class alone under the local Gradle 8.14.9. Not verified: the AGP wiring, CI.

---

## 2026-12-28: licence attribution in the Library (Phase 1, Library)

The Library's first page ends with the attribution lines of the shipped texts' licences, with web addresses opening in the browser (`docs/DECISIONS/0023`, proposed; plan 9 says an About screen, which does not exist yet). One new string resource in both languages. No dependency, no migration. Verified: `core/domain` tests with Kotlin 2.0.21, Python tests, `tools/check_*.py`. Not verified: Gradle, CI, the Compose screen or the Room reading on a device.

---

## 2026-12-27: a licence is never guessed (Phase 1, starter dataset)

The owner's rule, in 0014 section 6: `cleared` needs the terms page that was read, the date and a summary, and the build tool enforces it. Tanzil's and sunnah.com's pages were read on 2026-12-27 through a web-reading tool; Tanzil stays cleared and its attribution line now carries the link and copyright notice; sunnah.com stays pending. New optional field `evidenceSummary` in the content schema; `content.db` is unchanged. No page hash yet. Verified: Python tests and `tools/check_*.py`. Not verified: Gradle or CI.

---

## 2026-12-27: content check, English translation required (Phase 1, starter dataset)

`tools/build_content.py` now does what plan 9, sourcing step 7, asks: a reviewed text without an English translation stops the build, and one whose translation is still in review is left out (`docs/DECISIONS/0022`, proposed). The schema fixtures carry a placeholder translation. No layout change, no migration. Same verification as the entry below.

---

## 2026-12-27: the owner's decisions on 0014, 0019 and 0020

Base: `main` at `4a5d898`. Delivered as a patch.

- **0019:** prescribed items are ordered by prescribed points; general points only break ties.
- **0020:** browsing by context shows every match. `Library` now reads texts 900 keys at a time, because old SQLite binds at most 999 values.
- **0014:** `content/licences.json`: Tanzil cleared, sunnah.com pending with the reason. Licence pages were not read this time.
- All interface wording so far is approved (0021 for the facet and tag names).

No dependency, no new string resource, no layout change, no migration. **Verified:** `core/domain` tests with Kotlin 2.0.21; Python tests; `tools/check_*.py`. **Not verified:** Gradle or CI.

---

## 2026-12-27: occasions and context tags (Phase 1, starter dataset, first part)

Base: `main` at `26f770e`. Delivered as a patch.

**Added:** `content/package.json`, `occasions.json`, `contexts.json`, `README.md`; `tools/tests/test_content_dataset.py`; `docs/DECISIONS/0021` (proposed). **Changed:** STATUS, CHANGES.

No religious text, no dependency, no Android code, no database layout change and no migration. Nothing builds these files into the APK. The tag names are new user-visible wording and wait for the owner.

**Verified:** the Python tests and every `tools/check_*.py`. **Not verified:** CI.

**Open:** 0019, 0020, 0021.

---

## 2026-12-27: Library screen over content.db (Phase 1, Library, second part)

Base: `main` at `5f55d40`. Delivered as a patch.

**Added:** `core/domain/.../content/ContentStore.kt`, `Library.kt`, `LibraryTest.kt`; `core/data/.../content/` (Room entities, DAO, database, store); `app/.../LibraryScreen.kt`, `LibraryScreenTest.kt`; `content/schema/fixtures/valid/library.json` (synthetic); `tools/tests/test_content_reader.py`; `docs/DECISIONS/0020` (proposed).

**Changed:** `MainActivity`, `ShellScreen` (Library button, only when the APK carries content), `RafiqApplication`, both `strings.xml`, `Theme.kt` (`RafiqTheme.arabicText` exposes the existing Arabic style; no new value), `tools/check_strings_allowlist.txt`, `ci.yml` (the emulator job builds the fixture database into the test APK), `.gitignore`, STATUS, CHANGES, DATABASE.

No new Gradle dependency. The emulator job installs `jsonschema==4.26.0` if missing, the pin the checks job already uses.

**Verified:** `core/domain` tests with Kotlin 2.0.21, not the project's version; the domain and data sources type-checked against hand-written Android and Room stubs; the Python tests and every `tools/check_*.py`. **Not verified:** a Gradle build, Room's code generation, the app module, any Compose or instrumented test.

**Open:** 0019, 0020.

---

## 2026-12-27: context retrieval rules (Phase 1, Library, first part)

Base: `main` at `2a7d954`. Delivered as a patch.

**Added:** `core/domain/.../content/ContextRetrieval.kt` (before: nothing) and `ContextRetrievalTest.kt`, 13 tests; `docs/DECISIONS/0019` (proposed). **Changed:** `docs/STATUS.md`: item 3 marked done, item 4 added from plan 28.

No dependency, no user-visible string, no Android code. Nothing calls the class yet.

**Verified:** all `core/domain` tests compiled with Kotlin 2.0.21 (the one inside a local Gradle), not the project's 2.5.0; the Python tests and every `tools/check_*.py`. **Not verified:** a Gradle build or CI.

**Open:** 0019.

---

## 2026-12-27: string check flags hard-coded literals in screens

Base: `main` at `c6bd08e`. Delivered as a patch.

**Changed**, with what was there before:

| File | Before | After | Why |
| --- | --- | --- | --- |
| `tools/check_strings.py`, `lex`, `context`, `is_sink`, `never_shown` | three regexes that matched a literal written directly after a known call or argument name | every literal is read; in a file with a `@Composable` any literal with words fails, elsewhere one handed to something visible | a branch, `?:`, a raw string, our own composable, a variable and `setContentTitle` all passed |
| `tools/check_strings.py`, letter test | `[A-Za-z]` or the whole Arabic block | `str.isalpha`, after removing templates and escapes | Arabic-Indic digits counted as words, `"$count"` was flagged |
| `tools/check_strings.py`, `strip_comments` | a separate function | folded into `lex` | one pass; no other tool imported it |
| `tools/check_strings_allowlist.txt` | two comment lines | 10 entries with their reasons | identifiers in screen files: routes, test tags, language tags, one URI |
| `tools/tests/test_check_strings.py` | 16 tests | 29 tests | the cases above and the exemptions |
| `docs/STATUS.md` item 3 and "Not in the repo" | item 3 expected two missing Arabic keys | says none was missing | both keys are `translatable="false"` |

Line numbers after the change: `check_strings.py` docstring 4-17, `lex` to `never_shown` 43-164, the new scan loop in `scan_kotlin` 175-192; allowlist 3-18; `test_check_strings.py` the two new classes start before `Parity`; `STATUS.md` 29 and 38-40.

No Kotlin, resource or manifest file changed, and no user-visible string was added or reworded.

**Verified:** 120 Python tests, every `tools/check_*.py`, and the content build check. A literal added to a copy of `TasbeehScreen.kt` made the check fail. **Not verified:** CI (not run on this patch).

**Open:** XML and the manifest are not scanned. The close button's glyph in `FloatingBubble.kt` has no letters and passes; its spoken label is `floating_close`.

---

## 2026-12-25: design tokens and theme layer

Base: `main` at `ff6660b`. Delivered as a patch.

**Changed:** `Colors.kt`, `Fonts.kt`, `Spacing.kt` and `Type.kt` are merged into one `Tokens.kt`; raw tokens are `internal` and screens use `RafiqTheme.*`. `RafiqFonts`, `RafiqTypography` and `LocalScriptTypography` are gone. `tools/check_contrast.py` reads `Tokens.kt`. Decision 0016.

**Added:** `tools/check_design_tokens.py`, its tests and a CI step.

**Verified:** the Python tests and every `tools/check_*.py`; a type-check of the design system, the three screens and `core/domain` with Kotlin 2.0.21 against hand-written Compose stubs. **Not verified:** no real compile against Compose, no Gradle build, lint or device test.

---

## 2026-12-25: user.db on Room and the one-button tasbeeh counter

Base: `main` at `bbab480`. Delivered as a patch.

**Added:** the five domain files of `docs/handoffs/2026-12-25-tasbeeh-domain-source.md`, unchanged; `TasbeehController` (pure Kotlin); Room entities, DAO, database and store in `core/data`; `RafiqApplication`; `TasbeehScreen`; unit and instrumented tests; a process-death phase for the count in `tools/ci_emulator_test.sh`; decision 0015.

**Changed:** version catalog (Room 2.8.5, KSP 2.3.13); a display style for the number in `Type.kt`; a shell button and the route to the counter. **CI now runs `:core:domain:test`:** `testDebugUnitTest` never included the plain Kotlin module, so its earlier tests were not running.

**Verified:** 95 Python tests, the six `tools/check_*.py`, and the 22 `core/domain` tests compiled with Kotlin 2.0.21 (the compiler inside a local Gradle), not the project's 2.5.0. **Not verified:** any Gradle build, KSP, Room, lint, or instrumented test. No dependency checksum was written.

**Open:** the key `free` for the plain counter was chosen by Claude; the session idle time and save delays are the handover's proposed defaults.

---

## 2026-12-24: Phase 1 item 1, content build tool

Base: `main` at `0e05940`. Delivered as a patch.

**Added:** `tools/build_content.py` (content files to `content.db`), `tools/tests/test_build_content.py`, `docs/DATABASE.md`, `docs/SPIKE_ROOM_PREBUILT_DB.md`, a CI step that builds the valid fixture twice and compares the bytes.

**Changed:** `check_contracts.content_semantics` now calls the build tool, so the content rules live in one place. It replaced a smaller copy of those rules. The two `tools/check_content.py` mentions in `content.schema.json` (no such file existed) now name the build tool. The schema itself is unchanged.

**Verified:** 95 Python tests on 3.13 and 3.12, the six `tools/check_*.py`, two byte-identical builds. **Not verified:** the CI run itself, anything with Room or on a device (no Gradle file changed).

**Open:** see "Gaps between the plan and the schema" in `docs/DATABASE.md`.

---

## 2026-12-23: Phase 0 item 6, font specimen with the B3 direction

Base: `main` at `de122fd`. Delivered as a patch.

**Font mapping.** Amiri for Arabic body, titles and adhkar (the owner asked for a Naskh face); IBM Plex Sans Arabic only for the small Arabic `label` style, because at label sizes it was clearly easier to read than Amiri when both were rendered from the bundled files on a desktop (not on Android); Source Serif 4 for all Latin (the owner's choice). Amiri and Plex Sans Arabic have no Medium file, so Medium styles render Regular. `plex_sans_variable.ttf` is now unused.

**Changed**
- `Fonts.kt`, `Type.kt`: bundled families; new `RafiqFonts.labelArabic`.
- `core/domain` `Digits.kt` + `DigitsTest.kt`: `localizeDigits`; digits follow the app language (`docs/DECISIONS/0010`).
- `SpecimenScreen.kt`, strings: the specimen described in `docs/FONT_SPECIMEN.md`.
- `SpecimenScreenshotTest.kt`, `tools/ci_emulator_test.sh`, `ci.yml`: PNG pages of the specimen on API 26, 34, 35, uploaded as `specimen-png-api-<n>`. No new dependency. A missing capture fails the emulator job.
- `docs/DECISIONS/0010`, `FONT_SPECIMEN.md`, `STATUS.md`, `PHASE0_PROGRESS.md`, `CHANGES.md`.

**Correction.** `gradle/verification-metadata.xml` exists and is enforced on `main` (`org.gradle.dependency.verification=strict`, PR #5, merge `757499c`). Text saying it does not exist or is not enforced is out of date; that text was in `docs/STATUS.md` and is corrected there.

**Verified here:** 53 Python tests; the six `tools/check_*.py`, 0 problems; `DigitsTest` and `LanguageChoiceTest`, 9 tests, compiled with Kotlin 2.0.21 (the project uses 2.5.0) and run with JUnit 4.13.2. **Not verified:** Gradle build, Compose compilation, lint, any instrumented test, the screenshot capture, rendering on a device.

**Open:** owner's B3 sign-off; `STATUS.md` item 2 also asks for a build that fails when the B3 input is unset, which this does not add.

---

## 2026-12-19 (closure branch): approved deletions 1-22 executed

Branch `phase0/closure` on `main` `524d41b` (CI run `50485394353` green on that SHA). Removed exactly the 22 paths of
`docs/DELETION_LIST.md` rows 1-22 (toolchain-probe workflow and project, duplicate report/list copies, old checksum
files). Rows 23-28 (stray patch/checksum files) left for the owner. No code, dependency or workflow other than the
probe changed; `check_workflows` now sees 3 workflow files. Verified locally: 53 Python tests, six checkers, no
reference to `toolchain-probe` outside history notes. `fonts-fetch` and `deps-verification` could not be dispatched from
the Claude session (`HTTP 403 Resource not accessible by integration`): owner task. No CI run on the branch yet.

---

## 2026-12-19 (later): CI verified green on 4343dbf; records only

No code change. `main` is `4343dbf` (tree equals the earlier conflict-marker fix). Run `50484078343` (push, success):
repository checks, build and unit tests (lint step included), and the emulator jobs on API 26, 34, 35 all passed.
Read from the job logs: each emulator job `2 test(s) executed, 0 failed, 0 skipped`
(`LanguageSwitchInstrumentedTest`, `LanguageSelectionUiTest`), and the persistence summary reports phase 1 PASS and
phase 2 PASS on all three. This closes the open point of the entry below: the new tests compile and pass in CI.
Compile warning seen, not acted on: `createAndroidComposeRule` is deprecated in favour of the `v2` variant (its
dispatcher semantics differ; changing it is a test change, not needed for Phase 0).
Changed: `docs/PHASE0_PROGRESS.md`, `docs/COMPLETION_REPORT.md` and this file. Verified here: Python tests and the six
checkers (see delivery notes); nothing else ran locally. Open decisions: unchanged (see entry below). Still not done by
anyone: manual S1-S7 on Honor X7b, A-0.3, T-0.3, A-0.1, `fonts-fetch`, `deps-verification`, the manual deletions.
One run per SHA is not flakiness evidence.

---

## 2026-12-19: CI never started on 28dc936 (conflict markers in ci.yml); language tests still unrun

Base: `main` at `28dc936` (`Rafiq phase0 ui language tests 2026 12 18`, parent `07bde59`). One content fix plus a
checker hardening. The 2026-12-18 entry about the UI-driven language tests that was drafted for this file did not
land with the owner's merge, so its substance is recorded here once.

**Failures investigated (original logs read, nothing re-run)**

1. Run `50383112683`, commit `28dc936`, push, `failure`. Zero jobs, zero logs (`gh run view --log` says "log not
   found"; the run name is the file path `.github/workflows/ci.yml`, not "CI"). `ci.yml` at that commit contains
   `<<<<<<< HEAD` / `=======` / `>>>>>>> dcc78bd (...)` at lines 204-207, left by the manual merge of the language-test
   commit; `yaml.safe_load` fails with "could not find expected ':'" at line 204. Classification: **workflow defect
   introduced by the merge**, not a test, dependency or emulator failure. Consequence: `LanguageSelectionUiTest`,
   `LanguagePersistenceInstrumentedTest`, `LanguageTestSupport`, `ui-test-junit4` and the persistence block of
   `tools/ci_emulator_test.sh` have **still never been compiled or run by any CI**.
2. Run `50322589554`, commit `11d073d`, pull_request, attempt 1: only `language switch on API 34` failed (API 26, 35,
   repository checks, build and unit tests passed). First error in that job's log: `Could not GET
   'https://repo.maven.apache.org/maven2/org/jetbrains/kotlin/kotlin-stdlib/2.4.21/kotlin-stdlib-2.4.21.pom'.
   Received status code 429 from server: Too Many Requests`, while configuring the root project (script classpath),
   before any test code existed. The push run `50322576630` on the same commit passed all five jobs. Attempt 2 was
   cancelled by `concurrency: cancel-in-progress` when the next push (`16f0c84`) arrived. Classification: **external
   availability (rate limiting)**, no evidence of a code defect.
3. Older red runs on 2026-12-15/16 (`49647333950`, `49781269153`, `49786279677`, `49790499545`) are the Phase 0
   failures already analysed in `docs/DECISIONS/0009` and earlier records; not re-investigated here.

**Changed**
- `.github/workflows/ci.yml`: markers removed; the line between them (append `persistence-summary.md` to the step
  summary when it exists) kept. The HEAD side was empty.
- `tools/check_workflows.py`: reports merge-conflict markers (with line numbers) and YAML that does not parse as
  normal problems instead of a raw traceback. `tools/tests/test_checks.py`: 3 new tests.
- Docs: `docs/CHANGES.md` (ز), `docs/COMPLETION_REPORT.md`, `docs/DELETION_LIST.md` (§C rows 27-28:
  `docs/DO-NOT-COMMIT-*` were committed), `docs/PHASE0_PROGRESS.md`, `docs/DECISIONS/0009` (g),
  `docs/DELIVERY_MANIFEST_2026-12-19.md`.

**Substance of the unrun language-test delivery (for the record)**
`LanguageSelectionUiTest` taps the real radio options in `MainActivity` and checks title, selected option, resource
language, app label, configuration and window layout direction and the stored override;
`LanguagePersistenceInstrumentedTest` runs two instrumentation phases around `adb shell am force-stop` and counts
only with `OK (` plus a logcat marker; Gradle excludes it (`notClass`); `ui-test-junit4` comes from the Compose BOM;
`docs/MANUAL_LANGUAGE_VERIFICATION.md` and `tools/manual/language_evidence.sh` cover the manual S1-S7.

**Verified here:** `python3 -I -m unittest discover -s tools/tests` = 53 tests OK; the six `tools/check_*.py` = 0
problems; `check_workflows` reports the real broken file (lines 204, 205, 207) and passes the fixed tree;
`yaml.safe_load` of the fixed `ci.yml`; `dash -n` on both shell scripts. **Not verified (no Android SDK, Maven and
Gradle hosts blocked in this session):** Gradle configuration, Kotlin compilation, unit tests, lint, any instrumented
test on API 26/34/35. No CI run exists for the fix.

**Open decisions (not closed):** the three from the Gradle 9.9.4 entry stay open. New: (a) whether to counter Maven
Central 429s (options, none applied: re-run on failure, a second mirror repository, Gradle HTTP retry settings;
a mirror is a supply-chain choice and should follow `deps-verification`); (b) whether CI's API 26 emulator may count as
the Android 8 evidence for S2/S3/S5 (proposal in `docs/MANUAL_LANGUAGE_VERIFICATION.md` section 4); (c) deleting
the stray delivery files listed in `docs/DELETION_LIST.md` section C.

---

## 2026-12-18: Gradle 9.9.4, branch `build/gradle-9.9.4`

Base: `main` at `9219465`. Moves the toolchain from Gradle 9.6.0 to 9.9.4, the current release
(published 2026-12-10, confirmed from `services.gradle.org/versions/current`). 9.9.4 fixes a critical
code-injection issue in the Kotlin DSL plugin accessors plus a high-severity one. No application code was
touched.

### 1. The wrapper moved to 9.9.4

`gradle/wrapper/gradle-wrapper.properties` now points at `gradle-9.9.4-bin.zip`. The jar and both scripts are
the ones the 9.9.4 wrapper task generates, not the old 9.6.0 ones: `gradle/wrapper/gradle-wrapper.jar`
(43764 -> 49154 bytes), `gradlew` (8733 -> 8656) and `gradlew.bat` (2937 -> 4888). They were generated in a
scratch project with the 9.9.4 distribution and the task was run twice, so the jar and scripts come from the
new version rather than the old one; the properties file gained the two keys 9.9.4 writes (`retries`,
`retryBackOffMs`).

The distribution download was checked against the SHA-256 published at
`services.gradle.org/distributions/gradle-9.9.4-bin.zip.sha256`
(`b2e9488498a2495d12f499d55c9a16fc48b1961ef051d384e13276e333de9f9b`): match. The repository pins no
`distributionSha256Sum`, and this branch does not add one; see open decisions.

### 2. The CI pin had to move too, or the upgrade would have proven nothing

The workflows do not use `./gradlew`. They call `gradle`, which comes from `gradle/actions/setup-gradle`
configured with `gradle-version: '9.6.0'`. Bumping only the wrapper would have left every CI job running 9.6.0
and green, with the new version never exercised.

- `.github/workflows/ci.yml`: `gradle-version` 9.6.0 -> 9.9.4 in the `build` and `emulator` jobs.
- `.github/workflows/deps-verification.yml` and `.github/workflows/toolchain-probe.yml`: same pin, so the
  verification-metadata generator and the toolchain probe stay on the version CI actually uses.
- `README.md` and the comment in `gradle/libs.versions.toml`: record 9.9.4.

`check_workflows.py` still reports 0 problems: no secrets, actions still pinned, permissions unchanged.

### 3. Deprecation: one warning, and it comes from AGP, not from this repository

Every Gradle invocation now ends with:

```
Deprecated Gradle features were used in this build, making it incompatible with Gradle 10.
You can use '--warning-mode all' to show the individual deprecation warnings and determine if they come from
your own scripts or plugins.
```

That summary line did not appear at all on the 9.6.0 run of the previous pull request (compared against the
`build and unit tests` log of run 50308549371), so it is new with 9.9.4. CI does not pass `--warning-mode all`,
so the individual warning is not in the CI log. Reproduced locally with 9.9.4 and `--warning-mode all`:

```
> Configure project :app
The Configuration.setVisible(boolean) method has been deprecated. This is scheduled to be removed in
Gradle 11. Consult the upgrading guide for further information:
https://docs.gradle.org/9.9.4/userguide/upgrading_version_9.html#deprecate-visible-property
```

It is emitted while configuring `:app`, i.e. by the Android Gradle Plugin, and it names no file in this
repository. Nothing in our own build scripts calls `setVisible`. It is a warning: nothing failed, and the
removal it warns about is Gradle 11, not Gradle 10.

### Verified

- `python3 -m unittest discover -s tools/tests`: 50 tests, OK.
- `check_strings`, `check_modules`, `check_manifest`, `check_workflows`, `check_contrast`, `check_contracts`:
  0 problems each.
- `gradlew --version` through the new wrapper reports Gradle 9.9.4 on JDK 17.
- CI, push run 50322576630 on `11d073d`: all five jobs success, total 7m26s.
  `repository checks` 10s, `build and unit tests` 2m47s, `language switch on API 26` 3m21s, API 34 4m33s,
  API 35 3m57s. The build job log shows `Provision Gradle 9.9.4`, `Welcome to Gradle 9.9.4`, and all three
  Gradle invocations `BUILD SUCCESSFUL` (49s, 1m31s, 37s).
- CI, pull_request run 50322589554 on the same commit: `repository checks` 6s, `build and unit tests` 3m30s,
  API 26 4m49s and API 35 4m12s success; API 34 failed at 2m42s with
  `HttpErrorStatusCodeException: Received status code 429 from server: Too Many Requests` while resolving
  `org.jetbrains.kotlin:kotlin-stdlib:2.4.21` during configuration. That is Maven Central throttling the
  runner, not the upgrade: the same job passed in the push run of the same commit, and the previous pull
  request hit the same 429 this morning. Re-run started, attempt 2.
- Timings are slower than the 9.6.0 run (build 3m30s vs 1m18s, emulators roughly 4-5 min vs 2-3) because the
  runner downloaded the 9.9.4 distribution and had no cache for it. Expect that to settle on later runs.

### Open decisions

1. **No wrapper checksum is pinned.** `0005` R8 asks CI to verify the Gradle wrapper checksum, and
   `gradle-wrapper.properties` still has no `distributionSha256Sum`. Adding the verified hash above is a
   one-line follow-up; it was left out here so this branch changes one thing.
2. **The wrapper and the CI pin can drift again.** CI runs `gradle` from setup-gradle, so the wrapper is not
   what CI tests. Switching the workflows to `./gradlew` would make the wrapper the single source of truth, but
   `gradlew` is committed non-executable (`100644`), so that change needs the exec bit set first.
3. **Kotlin Gradle plugin range.** JetBrains' fully tested range tops out at Gradle 9.7.0, so 9.9.4 is newer
   than what they test against. CI is green on it; if a future Kotlin upgrade starts failing, check this first.

---

## 2026-12-18: review fixes, branch `review/2026-12-18-fixes`

Base: `main` at `29be072`. The findings came from a code review of that commit. Each one was re-checked against
the code before it was changed; several line numbers in the review had moved.

Verified on this branch: `python3 -m unittest discover -s tools/tests` ran 50 tests, OK. `check_strings`,
`check_modules`, `check_manifest`, `check_workflows`, `check_contrast` and `check_contracts` each report 0
problems. **Nothing was compiled.** This session had no Android SDK and no Gradle, so every Kotlin and Gradle
change below is unverified until CI runs on the pull request. Read the Kotlin diff as needing a compile check,
not as tested code.

### 1. Content sat under the status and navigation bars (real bug, highest priority)

`targetSdk = 36`. From API 35, Android draws every app edge to edge whether it opts in or not, and the app had no
insets handling at all: `MainActivity` never called `enableEdgeToEdge()`, and both screens padded only with
`RafiqSpacing.gutter`. On any phone on Android 15 or later the app name, the back button and the last row of the
specimen list sat under the clock and the gesture bar. CI could not see it because the emulator matrix was 26
and 34 only.

- `app/src/main/java/com/rafiq/app/MainActivity.kt`: `enableEdgeToEdge()` before `super.onCreate`.
- `app/src/main/java/com/rafiq/app/ShellScreen.kt` and `SpecimenScreen.kt`: `Modifier.safeDrawingPadding()` as the
  first modifier on the scrolling `Column`, ahead of `.verticalScroll()` and `.padding(gutter)`. The `Surface`
  still fills the window, so the background colour still reaches the screen edges.
- `.github/workflows/ci.yml`: the emulator matrix is `[26, 34, 35]`. API 35 is the only level where this class
  of bug is visible. `system-images;android-35;google_apis;x86_64` was confirmed present in Google's SDK
  repository before adding it.
- `app/src/androidTest/.../LanguageSwitchInstrumentedTest.kt` and `gradle/libs.versions.toml`: comment only, the
  two places that said "API 26 and 34" now say "26, 34 and 35".

Replaced: nothing. No automated test covers insets, and the 26 and 34 emulator runs could never have caught it.
If you add a screen, give its root the same `safeDrawingPadding()`.

### 2. The type hierarchy was flat

`RafiqTypography.materialTypography` handed the same `TextStyle` to `bodyLarge` and `bodyMedium`, and again to
`titleLarge` and `titleMedium`. Material maps those pairs to different roles, so the app name and the "Language"
heading rendered at exactly the same size, and the status line was as large as the tagline.

- `core/designsystem/src/main/kotlin/com/rafiq/app/core/designsystem/Type.kt`: `ScriptTypography` gains
  `bodySecondary` and `titleSecondary`. Arabic 16sp/26sp and 20sp/30sp; Latin 14sp/21sp and 18sp/26sp.
  `materialTypography` now maps four roles to four distinct styles.
- `ScriptTypography` is a data class, so adding fields breaks positional construction. Both call sites use named
  arguments and still compile. Keep using named arguments there.

### 3. Language selection and navigation state

- `ShellScreen` read the global `LanguageSwitcher.current()` inside `remember { }`, so the value was captured on
  the first frame and never re-read, which is how the radio kept a stale selection. It now takes
  `selected: LanguageChoice` and `onSelectLanguage: (LanguageChoice) -> Unit` as parameters and reads no global
  at all. `MainActivity` passes `LanguageSwitcher.current()` on every composition, deliberately without
  `remember`, so the radios follow the locale the platform actually applied.
- `MainActivity`: `showSpecimen: Boolean` is replaced by a private `sealed interface Destination` with `Shell`
  and `Specimen`, persisted through a `Saver` so it survives the activity recreation that the language switch
  causes. A new screen adds a case instead of a second boolean.
- `core/designsystem/.../Theme.kt`: `LocalConfiguration.current.locales[0]` was indexed without an empty check
  and rebuilt the whole `Typography` on every configuration change. The language string is now read with an
  `isEmpty` guard and the script is `remember(language)`. It is keyed on the language string rather than on the
  `LocaleList` object on purpose: rotation and dark mode recreate the object, the language does not change.
- `ShellScreen`: the three radio rows sit in a `Column(Modifier.selectableGroup())`, so TalkBack announces "1 of
  3". Before, each radio was read as a standalone control. The inner column repeats `spacedBy(medium)`, so the
  visual spacing is unchanged.
- `app/src/main/AndroidManifest.xml`: `android:enableOnBackInvokedCallback="true"`, the predictive back opt-in
  for API 33 and above. Back navigation still goes through `BackHandler`, which uses the
  `OnBackPressedDispatcher` and is compatible with it.

Replaced: the `remember { LanguageSwitcher.current() }` read and the `showSpecimen` boolean.

### 4. There was no release build type

`app/build.gradle.kts` had a `debug` block only: no R8, no shrinking, and nowhere to put keep rules, so a release
build would have been an unminified debug-shaped APK.

- `app/build.gradle.kts`: `release { isMinifyEnabled = true; proguardFiles(getDefaultProguardFile(
  "proguard-android-optimize.txt"), "proguard-rules.pro") }`.
- `app/proguard-rules.pro` (new): comments only. Phase 0 has no reflection, serialization or JNI, so the Compose,
  AndroidX and Kotlin consumer rules are enough. Add a rule only with a comment saying what breaks without it.
- No `signingConfig` was added. Signing needs a keystore that is not in the repository, and it is the owner's
  decision.

Nothing builds `release` in CI yet, so the first real compile of this block is the owner's first release build.

### 5. CI could not see lint, and one step's condition never worked

- `.github/workflows/ci.yml`: `:app:lintDebug` now runs in the `build` job, right after
  `assembleDebug testDebugUnitTest`, reusing the SDK and the Gradle cache that job already set up. It fails the
  job, which is what catches MissingTranslation, RtlHardcoded, NewApi and SetTextI18n. AGP writes its reports to
  `app/build/reports/lint-results-debug.html` and `.sarif`; on a failure the existing "Annotate failure" step
  already turns the messages in `build.log` into annotations, so there is no separate summary step.
- Lint resolves the unit-test classpath a second time, so a Maven Central rate limit (HTTP 429) can fail this
  step on an otherwise clean branch. It happened once on 2026-12-18 and a re-run cleared it: re-run the job
  before looking for a code problem.
- `lint { textReport = true }` in the app module does **not** make AGP 9.4 write `lint-results-debug.txt`; only
  the HTML and SARIF reports appear. Do not re-add it expecting a text report, and do not add a step that reads
  that path: it will find nothing and pass silently.
- `.github/workflows/ci.yml`: the last emulator step used `${{ job.status }}` inside `run:`, where that context
  is not populated, so the condition was always true and the annotation step always ran. Split into a
  `Test summary` step (`if: always()`) and an `Annotate instrumented test failure` step (`if: failure()`).

### 6. Gradle ran modules one at a time

- `gradle.properties`: `org.gradle.parallel=true`. The three modules are independent.

### 7. Reference schema: the row-level-security columns had no index

`backend/supabase/schema.sql`. Every policy filters by `install_id`, and only `consents` had an index on it (as
the leading column of its primary key).

- Added `analysis_audit_install_id_idx`, `inferences_install_id_idx` and `recommendations_install_id_idx`.
- Added a comment block at the end of the file recording three things that are decisions, not oversights: there
  is no foreign key from `digest_id` because no digests table exists to point at, `inferences.evidence` has no
  size cap or retention while `analysis_audit` is capped at 90 days, and a service-role key bypasses row-level
  security entirely.

## Open decisions from the 2026-12-18 review

These were found, confirmed and left alone on purpose. Each needs the owner, not a guess.

1. **Debug `applicationIdSuffix`.** Plan 22.1 wants a suffix so debug and release can be installed side by side.
   It was not added, because the owner's own records conflict: `docs/EXECUTION_GUIDE.md` lists the exact value as
   pending ("[معلّق]") and its S5 line states the debug id is plain `com.rafiq.app`, while
   `docs/PHASE0_OWNER_ACTIONS.md` runs `adb ... com.rafiq.app` against a debug APK from CI in the pending manual
   acceptance steps. Picking `.debug` silently would change the installed id and invalidate those instructions.
   If he says yes: add `applicationIdSuffix = ".debug"` to the `debug` block, change the
   `get-app-locales com.rafiq.app` line in `tools/ci_emulator_test.sh` to `com.rafiq.app.debug`, and fix
   `docs/EXECUTION_GUIDE.md` lines 46, 315, 472 and 962 plus `docs/PHASE0_OWNER_ACTIONS.md` lines 44, 47, 48 and
   49.
2. **ViewModel, state holder and DI.** Nothing exists yet, and Phase 1 is the first phase that takes data. Decide
   it before the first repository lands. `ShellScreen` now takes its state as parameters, which is already the
   shape a ViewModel would feed; keep it that way rather than letting a screen read a repository directly.
3. **`:app` is allowed to depend on `:shared:contracts`.** `tools/check_modules.py` permits it, but that module
   applies no plugin by design (the same checker forbids one), so such a dependency would fail at configuration
   time. Left as it is because the module rules are owner-approved policy. Either drop `:shared:contracts` from
   `:app`'s set in that file, or give the module the `java-library` plugin and relax the "no plugin" rule for it.
4. **Empty `:core:data` module.** `app/build.gradle.kts` depends on it and it holds an empty manifest and an
   almost empty build file. Keep it as the seam for Phase 1, but do not call a repository from a composable once
   it fills up.
5. **`compileSdk` and `compileOptions` repeated in three build files.** A convention plugin or `buildSrc` would
   remove the duplication. Not done here: the module layout and the version catalog are owner-approved.
6. **Two locale stores.** AppCompat `autoStoreLocales` on API 26 to 32, the framework `LocaleManager` on 33 and
   above. That is correct, but every new locale code path must go through `LanguageSwitcher`, never through
   `AppCompatDelegate` directly.
7. **`LanguageChoice.fromTags` returns `SYSTEM` for an unsupported language.** A future Urdu build would show
   "System language" selected while the app runs in Urdu. Needs a fourth state or a different mapping, plus tests
   in `core/domain`.
8. **The script decision lives in the UI layer.** `if (language == "ar") arabic else latin` sits in `Theme.kt`.
   It belongs in `core:domain` as `ScriptChoice.forTag(tag)` with its own unit tests, so the rule is testable
   without a device.
9. **Dead weight, already listed for deletion.** `tools/toolchain-probe/` (a whole Gradle project),
   `.github/workflows/toolchain-probe.yml` and the duplicate files in `docs/` are all in
   `docs/DELETION_LIST.md`, with the exact `git rm` commands. They were not touched here: that list says the
   deletion is manual, so deleting or archiving them is the owner's call.

## Not verified, and how to verify it

- The Kotlin, Gradle and manifest changes have not been compiled. CI on the pull request is the first compile.
- `:app:lintDebug` has never run. If it fails, check whether the failure is pre-existing or caused by this
  branch. Fix a pre-existing one, or disable that single check with a comment inside a `lint { }` block. Do not
  add a blanket lint baseline.
- Nothing here tests back navigation or the system-bar insets on a device. The API 35 emulator job runs the same
  language-switch test as 26 and 34, so it proves the app still starts and switches language on 35, not that the
  insets look right. That still needs the owner's eyes on his phone.
- `docs/CHANGES.md` was not updated: it is the Arabic delivery log and this branch is not a ZIP delivery.
