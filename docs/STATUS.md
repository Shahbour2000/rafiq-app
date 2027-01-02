# Status

Current state of this repository. Written to be checked, not believed: every "done" line names the file that carries it and the check that proves it. Anything that exists only as a claim in an older document is listed under "Not in the repo".

Last verified: 2027-01-01 against `main` at `b5783c5` (items 26 to 34 landed; the five CI jobs green on run 53147028097). The floating counter and Quick Settings tile were tried by the owner on the Honor X7b on 2026-12-26; nothing after that has been on his phone.

## Current phase

**Phase 0 is closed.** The owner closed it on 2026-12-23: he signed off decision B3, dropped the build gate that item 2 below used to ask for, and then installed the debug APK built from `main` at `78f129c` and approved the specimen on his phone. Phase 1 has started: the content build tool is the first item, the tasbeeh counter the second. B1, B2, B18 and B24 were closed by the owner on 2026-12-24 (`docs/DECISIONS/0014`), so Phase 1 is not waiting on him for content decisions.

What that closure does not prove: the owner-side items below (signing-key backup, baselines on named devices, mockup approval, the manual S1–S7 matrix) have no artefact in this repository. They are his to hold, and nothing here claims otherwise.

## Done, with the artefact that proves it

| Item | Artefact | Check that proves it | Commit |
| --- | --- | --- | --- |
| Multi-module Gradle project that builds | `settings.gradle.kts` (`:app`, `:core:domain`, `:core:data`, `:core:designsystem`, `:shared:contracts`), `build.gradle.kts`, `gradle/libs.versions.toml` | `.github/workflows/ci.yml` build job | `44e4dd8` |
| Repository-shape checks wired into CI | `tools/check_strings.py`, `tools/check_modules.py`, `tools/check_manifest.py`, `tools/check_workflows.py`, `tools/check_contrast.py`, `tools/check_contracts.py` | `ci.yml` runs each one, plus `python3 -m unittest discover -s tools/tests` | `44e4dd8` |
| Language choice and persistence | `core/domain/src/test/kotlin/com/rafiq/app/core/domain/LanguageChoiceTest.kt`, `app/src/androidTest/java/com/rafiq/app/LanguageSwitchInstrumentedTest.kt` | the unit test runs in CI; the instrumented tests need a device | `44e4dd8` |
| Design system with a single font entry point, bundled fonts | `core/designsystem/src/main/kotlin/com/rafiq/app/core/designsystem/Tokens.kt`, `docs/DECISIONS/0010`, `docs/FONT_LICENSES.md` | green CI build, and the owner's sign-off on the specimen on his phone, 2026-12-23 | `4ca6aa8`, `78f129c` |
| Dependency verification enforced by the build | `gradle/verification-metadata.xml`, `gradle.properties` (`strict`), `.github/workflows/deps-verification.yml` | CI green on all five jobs, PR #5 | `757499c` |
| Content build tool (Phase 1, item 1): validates content files and writes `content.db` | `tools/build_content.py`, `docs/DATABASE.md`, `docs/SPIKE_ROOM_PREBUILT_DB.md` | `tools/tests/test_build_content.py` and the "Content build" step in `ci.yml`. Run on fixtures only; no real content exists | this patch |
| One fixed debug signing key, so a new APK installs over the previous one | `ci/debug.keystore`, `app/build.gradle.kts` (`signingConfigs.rafiqDebug`, used by the `debug` build type), `docs/DECISIONS/0018` | the CI artifact's signing certificate equals the keystore's certificate; `release` has no `signingConfig` | this patch |
| Font-fetch workflow (manual) | `.github/workflows/fonts-fetch.yml`, `docs/FONT_SPECIMEN.md` | downloads candidates and licences as an artifact; bundles nothing | `44e4dd8` |
| Phase 0 documentation set | `docs/PHASE0_PROGRESS.md`, `docs/PHASE0_OWNER_ACTIONS.md`, `docs/EXECUTION_GUIDE.md`, `docs/DECISIONS/` | documents only, no build effect | `44e4dd8` |

## Not in the repo, needs doing

- **The exported Room schema** (`core/data/schemas/`) is not committed, although `docs/DATABASE.md` says it must be. CI hands it out as the artifact `room-schema` (0052).
- **What the string check does not cover** is listed under "Limits" in `tools/check_strings.py` (a text scanner, not a Kotlin parser).

## Next items, in order, each as an acceptance test

1. **Dependency verification enforced by the build.** Done (`757499c`).
   - Acceptance: `gradle/verification-metadata.xml` exists in the repo, and `./gradlew --offline :app:dependencies` or the CI build fails when a dependency checksum is not in it. A test that passes today and must pass after: the CI build job runs with `--dependency-verification=strict` and still succeeds on a clean checkout.
2. **Fonts actually shipped.** Done (`4ca6aa8`), with B3 signed off on 2026-12-23.
   - The fonts and their licence files are bundled and `Tokens.kt` references them instead of a platform family.
   - There is no build gate: the owner dropped that requirement on 2026-12-23. No Gradle property has to be set and no build fails when the decision is absent. The decision is carried by `docs/DECISIONS/0010` and `Tokens.kt`.
3. **Arabic and English strings complete and in step.** Done (`2a7d954`; CI green on every job, as reported by the owner).
   - Acceptance: `python3 tools/check_strings.py .` passes, and flags hardcoded literals in the Compose screens (`tools/tests/test_check_strings.py`).
   - No Arabic key was missing. The only two keys without an Arabic entry, `language_arabic_name` and `language_english_name`, are `translatable="false"`: each language is shown under its own name.
4. **Library by occasion and context** (plan 28, Phase 1; plan 9). In progress. Taken from the plan on 2026-12-27, when items 1 to 3 were done.
   - Acceptance (plan 28): every item shows a source internally; prescribed and general are distinguishable; nothing unapproved; retrieval and context-combination tests; display tests in both languages.
   - Written as a patch on `2a7d954`: the retrieval and context-combination rules in `core/domain` (`ContextRetrieval.kt` and its tests). Landed as `5f55d40`. Proposed readings of the plan: `docs/DECISIONS/0019`.
   - Written as a patch on `5f55d40`: reading `content.db` through Room (`core/data/.../content/`), `Library` in `core/domain`, `LibraryScreen.kt` with its explanation lines, and `LibraryScreenTest.kt` in both languages over a synthetic fixture. Landed as `26f770e`. Proposed readings: `docs/DECISIONS/0020`.
   - Written as a patch on `939bb86`: a place for licence attribution (the end of the Library's first page, with links), read from the `licence` table. Proposed: `docs/DECISIONS/0023`.
   - `5e3fa08` (attribution) landed; the owner reported the seven checks clean and 134 tests passing.
   - Written as a patch on `5e3fa08`: the Android build makes `content.db` from `content/` and adds it to the APK when a reviewed text exists (`app/build.gradle.kts`; proposed: `docs/DECISIONS/0024`). Landed as `d86f677`; the owner reported 137 tests passing and CI green.
   - Left: nothing to write before reviewed content exists. CI: the Library work is green on `5e3fa08`.
5. **Reviewed starter dataset** (plan 28, Phase 1; plan 9): sources, Arabic originals, English translations, context tags. In progress.
   - Acceptance (plan 28): content checks; every item shows a source internally; prescribed and general distinguishable; nothing unapproved.
   - Written: `content/` with the occasions and context tags (no religious text), `tools/tests/test_content_dataset.py`, and how to add a text in `content/README.md`. Proposed: `docs/DECISIONS/0021`.
   - Decided on 2026-12-27: the interface wording of the Library and of the facets and tags; licence values (0014 sections 5 and 6: Tanzil cleared and sunnah.com pending, each with the terms page read, the date and a summary; the build tool refuses a cleared licence without them).
   - Written: the build tool requires an English translation for every shipped text (plan 9, step 7; `docs/DECISIONS/0022`).
   - Written as a patch on `d86f677`: the review record of plan 9 (reviewer, date, revision; a note on a general link), refused when missing.
   - `a796952` (review record) landed; the owner reported 142 tests passing, the seven checks clean and CI green.
   - The plan's five review states (only `approved` ships; a corrected row says why) landed as `5b443b3` and `63d9e47`: 145 tests passing, the seven checks clean; CI green.
   - `reviewedBy` holds a short handle or initials (0028).
   - Waiting on the owner: the texts, translations, sources and classifications, and his review of each. Hadith also waits on the sunnah.com licence, and Quran verses on the licence of their translation and a second source.
   - `939bb86` (the licence rule) landed; the owner reported the seven checks clean and 133 tests passing.
   - Left before a release: the Tanzil copyright notice of the downloaded file with `content.db` (the attribution line and link: item 4), and `evidenceHash` for each terms page.
   - The Quran's English translation is Rowwad's, from QuranEnc (`docs/DECISIONS/0023`); its licence row is pending.
   - Written: a Quran verse and its translations name a second source (`docs/DECISIONS/0030`), with tests in `tools/tests/test_build_content.py`. Not run by CI yet.

## Phase 2: schedules, reminders and prayer times

Started on 2026-12-28 on the owner's instruction to continue while Phase 1 waits on his texts (`docs/DECISIONS/0025`). Acceptance for the phase is plan 28's row; nothing below arms an alarm or shows a notification yet.

1. **Schedule engine** (plan 19): a schedule as data and its next occurrence. Landed as `c907e27`; CI green.
2. **Priority, merging, limits, quiet hours** (plan 19, decision 0013). Written: `NotificationPlan.kt` and `NotificationPlanTest.kt`. Proposed readings: `docs/DECISIONS/0026`. Landed as `11102ec`; CI green.
3. **Snooze** (plan 19). Written: `Snooze.kt` and `SnoozeTest.kt`. Landed as `4022ad8`; CI green (on `08e869a` the API 34 job failed to resolve a plugin; the re-run `ea862ed` is green).
4. **Cadence rule** (decision 0013). Written: `Cadence.kt` and `CadenceTest.kt`. Proposed readings: `docs/DECISIONS/0027`. Landed as `cfedd28`.
5. **Notification log** (plan 8, 19). Written: the `notification_log` table (`user.db` version 2), its migration with the pre-migration copy, `ReminderLog.kt` and `RoomReminderLog.kt`; `ReminderLogTest.kt` and `UserDatabaseMigrationInstrumentedTest.kt`. Proposed readings: `docs/DECISIONS/0029`. Nothing writes to it yet. Landed as `bfe4cd5`; CI green.
6. **Prayer-time engine** (plan 18). `PrayerTimetable.kt` landed as `08af2c7`. Written: `AdhanPrayerCalculator.kt`, its tests against seven published timetables, and the Adhan 0.0.7 source vendored in `com/batoulapps/adhan2` (the published artifacts do not load on Java 17). Proposed: `docs/DECISIONS/0031`. Landed as `647375a`; CI green, as reported by the owner.
7. **Manual changes** (plan 19, rule 4). Written: skip a day and move a day's time, in the schedule engine, and `OverrideTest.kt`. Nothing stores them yet. Proposed: `docs/DECISIONS/0032`. Landed as `5d8c7ba`; CI green, as reported by the owner.
8. **Waking: alarm, restart, clock and time-zone change** (plan 19). Written: `ReminderWake.kt` and `ReminderWakeTest.kt`, pure Kotlin; nothing on Android calls it yet. Proposed: `docs/DECISIONS/0033`. Landed as `862baa1`.
9. **Stored schedules and day changes** (plan 8, 19). Written: `user.db` version 3 (`schedule`, `schedule_override`), `ScheduleStore.kt`, `RoomScheduleStore.kt`, the two reminder permissions, and a time moved by hand into quiet hours waits for their end with a note. `docs/DECISIONS/0034`. Landed as `0c5a159`; CI green on `ff96019` (the sources heading, 0020), as reported by the owner.
10. **A reminder's life in the log** (plan 19, 19.2). Written: `ReminderRunner.kt` and `ReminderRunnerTest.kt`: one wake saved, then done, dismissed or ignored. Proposed: `docs/DECISIONS/0035`. Nothing on Android calls it yet. Landed as `5d1169e`.
11. **Delivery figures for lateness** (plan 19.1, T13). Written: `DeliveryReport.kt` and `DeliveryReportTest.kt`: per priority class, shown, too late, not delivered, median and worst lateness. Proposed: `docs/DECISIONS/0036`. No screen (0028). Landed as `b22ed65`; CI green, as reported by the owner.
12. **Occasion window of prayer-anchored reminders** (plan 19.1). Written: `OccasionWindow.kt` and `OccasionWindowTest.kt`: shown until the next prayer starts. Proposed: `docs/DECISIONS/0037`. Nothing on Android calls it yet. Landed as `34fa1b8`; CI green, as reported by the owner.
13. **No adhan in the build** (plan 18, acceptance 5). Written: `tools/check_no_adhan.py`, its tests and a CI step. Proposed: `docs/DECISIONS/0038`. Landed as `67b0666`; CI green, as reported by the owner.
14. **Prayer-anchored reminders move correctly** (plan 18, acceptance 3). Written: `PrayerAnchoredReminderTest.kt`, on the real calculator: another day, daylight saving, a new time zone, a new place. Tests only. Landed as `327b3cf`; CI green, as reported by the owner.
15. **Alarm, receivers and notification** (plan 19, 19.1). Written: `ReminderScheduler.kt`, `ReminderReceiver.kt`, `ReminderNotifications.kt`, `ReminderStores.kt`, `ReminderNotificationTest.kt`. Proposed: `docs/DECISIONS/0039`. Landed as `f411dde`; CI built the Android code, as reported by the owner.
16. **Reminders screen and the notification permission** (plan 19, 19.1). Written: `RemindersScreen.kt` (morning, evening, before sleep: on or off, and a time), `EssentialReminders.kt`, `ScheduleStore.changedAt` from the existing `updated_at` column (no migration), `EssentialRemindersTest.kt`, `RemindersScreenTest.kt`. All three start off. Proposed: `docs/DECISIONS/0040`. Landed as `2246c94`; CI built the Android code, as reported by the owner.
17. **Stored place, quiet hours and cadence level** (plan 8, 18, 19). Written: `user.db` version 4 (`prayer_settings`, `quiet_hours`, `cadence`), `MIGRATION_3_4` and its test, `ReminderSettingsStore.kt`, `RoomReminderSettingsStore.kt`; `ReminderScheduler.kt` reads all three. No screen writes them yet, so nothing changes on a phone. The migration was approved by the owner (2026-12-31). Proposed: `docs/DECISIONS/0041`. Landed as `3aa0c06`; CI green, the migration test included, as reported by the owner.
18. **Quiet hours on the reminders screen** (plan 19). Written: `QuietHoursSetting.kt` and its tests, a switch and two times on `RemindersScreen.kt`, a note on a reminder that falls inside them. Off by default. No migration. Proposed: `docs/DECISIONS/0042`. Landed as `8a4b603`; CI green, as reported by the owner.
19. **Snooze on the notification** (plan 19). Written: a "Later" button, then 10, 30 or 60 minutes, at most twice; `ReminderRunner.snooze` and the return in `ReminderWake.kt`/`Snooze.kt` with their tests; `user.db` version 5 (`notification_log.snoozed_until`), `MIGRATION_4_5` and its test. Proposed: `docs/DECISIONS/0043`. Landed as `221649d`; CI green, as reported by the owner.
20. **Names on the notification** (plan 19). Written: the highest class gives the title and the other merged occasions are listed under it; `Notification.occasions` and its tests, `reminderText` with an instrumented test. The digits on the snooze buttons now follow the app language (0010). No migration, no new string. Proposed: `docs/DECISIONS/0044`. Landed as `81c1cda`; CI green, as reported by the owner.
21. **A tap on a reminder is not ignoring it** (plan 19.2). Written: `ReminderRunner.opened` and the `OPENED` outcome with their tests; the tap carries the reminder to `MainActivity`. No migration, no new string. Proposed: `docs/DECISIONS/0045`. Landed as `b1bd952`; CI green, as reported by the owner.
22. **A reminder shows the time it was due** (plan 19.1). Written: the notification carries its own time instead of the time it arrived, with an instrumented test. No migration, no new string. Proposed: `docs/DECISIONS/0046`. Landed as `a0afff7`; CI green, as reported by the owner.
23. **Daylight-saving days** (plan 19). Written: a time the clock skips is due at the first minute after the gap, and quiet hours never end in the past in a repeated hour; `LocalTimes.kt` and the tests. No migration, no new string. Proposed: `docs/DECISIONS/0047`. Landed as `96b52c8`; CI green, as reported by the owner.
24. **A restart is not ignoring a reminder** (plan 19.2). Written: a reminder shown before the phone restarted and not answered is recorded `CLEARED`, not ignored; `ReminderRunnerTest.kt`, `ReminderLogTest.kt`. No migration, no new string. Proposed: `docs/DECISIONS/0048`. Landed as `148c4d0`; CI green, as reported by the owner.
25. **Delivery figures readable on a phone** (plan 19.1, T13). Written: a debug build writes the last 14 days by class, and the standby bucket, to logcat (`adb logcat -d -s RafiqDelivery`); `deliveryLines` and its tests. No screen, no migration, no new string. Proposed: `docs/DECISIONS/0049`. Landed as `1ed7df4`; CI green, as reported by the owner.
26. **Secret scan of the repository and the APK** (plan 15, 25). Written: `tools/check_secrets.py`, its tests and two CI steps. No screen, no migration, no new string. Proposed: `docs/DECISIONS/0050`. Landed as `027f5d9`; CI green, as reported by the owner.
27. **The string check covers XML, plurals and format values** (plan 25). Written: `tools/check_strings.py` and its tests. No screen, no migration, no new string. Proposed: `docs/DECISIONS/0051`. Landed as `b8476cd`; CI green, as reported by the owner.
28. **The Room schema from CI** (plan 25). Written: `tools/check_room_schema.py`, its tests, and CI steps that export the schema, refuse a change to a committed version and upload it. No screen, no migration, no new string. Proposed: `docs/DECISIONS/0052`. Landed as `1fb2f67`; CI green, as reported by the owner.
29. **Network and permission rules checked** (plan 15). Written: `tools/check_network.py` (no web address in the app, no crash reporting or analytics library), a permission check of the built APK in `tools/check_manifest.py`, their tests and two CI steps. No screen, no migration, no new string. Proposed: `docs/DECISIONS/0053`. Landed as `1eddcc6`; CI green, as reported by the owner.
30. **Every control is named and at least 48 dp** (plan 16, 25). Written: an instrumented test over the shell, the floating explanation, the counter, reminders and the specimen in both languages, and a 48 dp height on the text buttons. No new screen, no migration, no new string. Proposed: `docs/DECISIONS/0054`. Landed as `0c7f11a`; CI green, as reported by the owner.
31. **A damaged user.db is copied before Android deletes it** (plan 22). Written: the copying rule and its tests, a check at each opening, and an instrumented test. No screen, no migration, no new string. Proposed: `docs/DECISIONS/0055`. Landed as `caf9413`; CI green, as reported by the owner.
32. **The screens at twice the font size** (plan 16, 25). Written: two more cases of the accessible-controls test, in both languages, which also look for cut text. No new screen, no migration, no new string. Proposed: `docs/DECISIONS/0056`. Landed as `9871110`; CI green, as reported by the owner.
33. **The Library in the accessibility walk** (plan 16, 25). Written: the accessible-controls test now also walks the Library over the synthetic content, in both languages and at both font sizes. No new screen, no migration, no new string. Proposed: `docs/DECISIONS/0057`. Landed as `5012ff6`; CI green, as reported by the owner.
34. **A network security configuration** (plan 15). Written: the configuration, its rules in `tools/check_manifest.py` with their tests, and a device test that Android refuses cleartext. No screen, no migration, no new string, no permission. Proposed: `docs/DECISIONS/0058`. Landed as `b5783c5`; CI green, as reported by the owner.
35. **The cadence rule runs** (plan 19.2, 0013). Written: `runCadence` with its tests, called by `ReminderScheduler.kt` after each wake. With three reminders available nothing changes on a phone. No screen, no migration, no new string, no permission. Proposed: `docs/DECISIONS/0059`. Landed as `99a571b`.
36. **A stored cadence level out of range** (review of 2027-01-01, item 2). Written: `essentialOccasions` takes the nearest level instead of throwing, with its test. No screen, no migration, no new string, no permission. Landed as `f668d9d`.
37. **A reminder is not lost in silence** (review of 2027-01-01, item 3; plan 19.1). Written: one of the user's own is shown however late, with its own time, until a later one of its schedule comes; what did not arrive today or yesterday is listed on the reminders screen; tests. No migration, no permission; three new strings. Proposed: `docs/DECISIONS/0060`. Landed as `4f1056e`.
38. **The prayer-time screen, first part** (review of 2027-01-01, item 4; plan 18). Written: coordinates, method and Asr are saved, and the day's times shown; tests. No migration, no permission. Proposed: `docs/DECISIONS/0061`. Landed as `aabb459`.
39. **Prayer times kept ahead** (review of 2027-01-01, item 5; plan 18). Written: 30 days in `user.db` (version 6, `prayer_times`), with a migration and its instrumented test. No permission, no new string. Proposed: `docs/DECISIONS/0062`. Landed as `bd5cf34`.
40. **Tests for the Android glue** (review of 2027-01-01, item 6). Written: instrumented tests for the scheduler (with a fake alarm), the routing of `MainActivity`, the floating counter's service, the tile and the drag. One seam in `ReminderScheduler`, no behaviour change. Proposed: `docs/DECISIONS/0063`. Landed as `0e0904e`.
41. **The request codes of the notification actions** (review of 2027-01-01, item 9). Checked: no two actions on screen share a `PendingIntent`, so nothing changed but a comment. Proposed: `docs/DECISIONS/0064`. Landed as `eb1f390`.
42. **The essential reminders stay P1** (review of 2027-01-01, item 1; the owner, 2027-01-02). The cadence rule judges the smart reminders (P2, P3) only; nothing registers one yet, so the level does not move. Decided: `docs/DECISIONS/0066`. Landed as `58ac2e7`.
43. **Retention** (review of 2027-01-01, item 7; plan 13.3). Written: after 90 days reminder rows and ended sessions are folded into `reminder_history` and `tasbeeh_total` (`user.db` version 7) and deleted, on each wake; tests. No permission, no new string. Proposed: `docs/DECISIONS/0067`. Landed as `a329fdc`.
44. **Design personas** (the owner, 2027-01-02). Written: `personas.yml`, run by hand at the end of each phase; not yet run. Decided: `docs/DECISIONS/0068`.
45. **Exact alarms** (B22; the owner, 2027-01-02). Written: `SCHEDULE_EXACT_ALARM`, an exact alarm beside the inexact one where allowed, and one line on the Reminders screen where not; not yet built or run. Proposed: `docs/DECISIONS/0069`.
46. Still to do: the rest of plan 18 (corrections, high-latitude rule, city list, GPS, default method, travel question); schedules anchored to a prayer; the prayer-anchored occasions of the higher cadence levels (0027); the other reminder screens (the "not delivered" list, the reliability guide, diagnostics; 0028). The second prayer-time cross-check is dropped (owner, 2026-12-30).

## Waiting on the owner (skipped, not blocking other work)

- Phase 1: the texts, translations, sources and classifications, and his review of each. What needs him: `docs/reviews/PHASE1_TEXTS.md`.
- The sunnah.com licence.
- The Rowwad translation's licence: its page does not mention apps or offline copies (0023).
- Which second source verses are compared with (0030; recommendation pending in 0023).
- The Room schema file: download the `room-schema` artifact of a green run into `core/data/schemas/` and commit it (0052).
- Measured lateness (T13) and the 24-hour battery test: his phones (the figures: item 25 above).

## Stated by the owner on 2026-12-30

- No licences for the religious content; Arabic first; English is postponed. Later the same day: the build tool stays as it is, both requirements included (0034), and English content is a later item.
- The second source for verses is not to be pursued further for now.
- One comparison is enough for the prayer-time test: the Adhan tables stay as they are (0031).
- No deploy and no migration run. The `user.db` migration of 0034 is approved as code.

## Waiting on the app's design (0028)

- Prayer-time settings and display (plan 18).
- The About screen with the attribution (0023) and the open-source notices (0031).
- The other screens of the reminders: the rest of the settings, the "not delivered" list, the reliability guide and the owner diagnostics (plan 19.1).

## Owner's items of 2026-12-25, in order

1. **user.db on Room, with the counter (one screen, one number, one button).** Done (`ff6660b`, PR #7; CI green on every job, as reported by the owner). Record: `docs/DECISIONS/0015`.
2. **Floating counter over other apps.** The report was given on 2026-12-26 and the owner chose both an overlay and a Quick Settings tile. Built and landed as `625bc95` (CI green on every job). **Tried by the owner on his Honor X7b (Android 14) on 2026-12-26: the tasbeeh counter, the floating bubble over other apps and the Quick Settings tile all work.** He called the design provisional on that date ("the designs will change later"), so no design work is done on it now. Record: `docs/DECISIONS/0017`.
3. **Design tokens file and theme layer; no literal colour, font size or dp in screens.** Written and compiled: landed as `3acc9b0`, CI green on it. Taken before item 2 on the owner's instruction of 2026-12-24, so that the floating counter is built on the tokens. `tools/check_design_tokens.py` guards it. Record: `docs/DECISIONS/0016`.

## Settled by the owner on 2026-12-23

- **Cadence and quiet defaults** (`docs/DECISIONS/0013`): the daily question re-offers itself calmly, inside the app only, never as a notification, with no counts and no reference to a skip, and it is **not a cadence signal at all** - its answers and skips are excluded, so skipping can never move a level; the three essential occasions (morning, evening, before sleep) are the baseline and sit outside the AI's allowance, which defaults to three a day and one an hour; and the cadence follows consistency - 3, then 5, then up to 8 essential occasions a day - one level per 14 days on two explicit ratios (completion and dismissal of reminders only), easing off rather than pushing, with the level never shown and no return message ever. The window lengths and percentages are proposed implementation defaults, open to tuning; the shape is his. Contract: `shared/contracts/docs/NOTIFICATION_POLICY.md`.
- **B3 on hardware** (2026-12-23): the owner installed the debug APK from `main` at `78f129c` (CI run 51342666812) and approved the specimen on the device. The specimen item is closed; see `docs/DECISIONS/0010`.
- **Mood vocabulary** (`docs/DECISIONS/0011`): five states and a skip - مرتاح (content), شاكر (grateful), حزين (sad), قلق (anxious), مضغوط (overwhelmed). No "other". The same five codes serve the stored answer, the histogram, the content tags and the digest (`shared/contracts/docs/MOOD_STATES.md`).
- **The calm principle** (`docs/DECISIONS/0012`): Rafiq is a dhikr companion, not a nagging app you have to keep opening. No streaks, badges, points or "you missed"; few notifications, quiet by default; nothing requires opening the app to stay on top of it; personalization works quietly in the background. Written into plan section 1 and carried into every later item.

## Plan items that contradict the calm principle and need his decision

Recorded in `docs/DECISIONS/0012`. Two of these are now answered in `docs/DECISIONS/0013` (the mood question's re-offer and the notification defaults). Still open: the time-anchored morning, evening and before-sleep occasions starting on (19, P3); the Level 2 approval queue and suggestions history (11, 6d); the "not delivered" list on the Today screen (19.1); in-app battery guidance (19.1); the backup reminder (22.7); tasbeeh totals reaching a screen (13); the size of the settings surface (6, 16).

## Open decisions

- B3: closed. Signed off by the owner on 2026-12-23: Amiri for all Arabic including the small labels, Source Serif 4 for Latin, numerals follow the app language. Record: `docs/DECISIONS/0010`.
- B1, B2, B18, B24: **closed by the owner on 2026-12-24** (`docs/DECISIONS/0014`). He reviews the content himself, one reviewer plus the automated checks; sources are Tanzil for the Arabic Quran and sunnah.com for hadith and the English translation; every text is stored with its own source and version so a source swap is a change in one place.
- The IBM Plex Sans Arabic files and their licence text are now unused. Removing them is a separate decision.
- Whether instrumented tests (`app/src/androidTest`) are part of the definition of done. They run and pass in CI on API 26, 34 and 35; the question is whether that counts, or only the owner's own phone does.

## Constraints that must not be broken

- Claude never pushes. Work is delivered as a branch or a patch and is reviewed before it reaches `main`.
- Phase 1 does not start until Phase 0 is closed by the owner (closed 2026-12-23) and B1, B2, B18 and B24 are answered (both done: 2026-12-23 and 2026-12-24).
- Nothing is deployed.
- The model for delivery work is Sonnet 5.6.

## How to run the checks

```
./gradlew build
python3 -m unittest discover -s tools/tests -v
python3 tools/check_strings.py .
python3 tools/check_modules.py .
python3 tools/check_manifest.py .
python3 tools/check_workflows.py .
python3 tools/check_contrast.py .
python3 tools/check_design_tokens.py .
python3 tools/check_contracts.py .
python3 tools/check_no_adhan.py .
python3 tools/check_room_schema.py .    # after a build
python3 tools/check_network.py .
python3 tools/check_secrets.py .
python3 tools/build_content.py content/schema/fixtures/valid/minimal.json --check
```
