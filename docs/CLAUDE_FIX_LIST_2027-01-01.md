# Review findings of 2027-01-01, for the Claude session

What this is: a full read of `main` at `b5783c5` (plan v0.3.10, `docs/STATUS.md`, `CLAUDE_CHANGELOG.md`, decisions
0001 to 0058) against the code itself. Every item below belongs to a plan item Claude owns: plan 18, plan 19 and
19.1, decision 0013, and the reminder decisions 0033 to 0049. Instinct changed none of them. The owner-side fixes
made in the same review are recorded in `CLAUDE_CHANGELOG.md` under 2027-01-01.

Most serious first. Each says where it is, why it matters, and what to do. Where the plan leaves a number open,
that is said rather than filled in.

## 1. The essential occasions are P1, but the cadence rule only reads P2 and P3

- `core/domain/src/main/kotlin/com/rafiq/app/core/domain/schedule/EssentialReminders.kt:35` saves every essential
  reminder as `PriorityClass.P1`.
- `core/domain/src/main/kotlin/com/rafiq/app/core/domain/schedule/Cadence.kt:47-50` counts only `P2` and `P3` as
  evidence.
- So the rule that moves a user between 3, 5 and 8 occasions a day can never see the reminders it is meant to
  measure. Each side has its own test and both pass, which is why CI is green on it.
- Unused so far: `cadenceOn`, `reminderEvents` and `saveCadence` are called from tests only; `soonestOccurrences`
  from nothing at all.
- **The owner must answer one line before this changes:** are the essential occasions `P3` (the plan's own table:
  "P3 time-anchored occasions: morning, evening, before sleep"), with a manual change to one day promoted to `P1`
  by `DayOverride` (`ScheduleEngine.kt:25` already does exactly that), or are they `P1` and the rule counts `P1`
  too? Recommendation: `P3`, which keeps both the table and rule 4 of plan 19 intact. Do not change the stored
  priority before he answers: the log rows already carry `P1`, and the change needs a decision on old rows.

## 2. One bad stored cadence level stops every reminder

- `Cadence.kt:29`: `essentialOccasions(level) = OCCASIONS[level]`, with no bounds. The level comes from the
  database (`ReminderScheduler.kt:125`).
- A stored level of 3 or more throws; the whole wake is caught at `ReminderScheduler.kt:132`, and nothing is shown
  or armed at all. Nothing writes a level today, so this is latent rather than live.
- Fix: `OCCASIONS[level.coerceIn(0, OCCASIONS.lastIndex)]`, with a test that passes an out-of-range value.

## 3. A reminder can be dropped silently, and the plan forbids that for P1 and P2

- `app/src/main/java/com/rafiq/app/ReminderScheduler.kt:35`: `FIXED_TIME_WINDOW = Duration.ofHours(1)` is the
  window for every fixed-time reminder.
- `ReminderScheduler.kt:160-170`: `setAndAllowWhileIdle`, and the manifest carries no exact-alarm permission, so
  on Android 12 and later an alarm can be an hour or more late in Doze or in a low standby bucket.
- `core/domain/src/main/kotlin/com/rafiq/app/core/domain/schedule/ReminderWake.kt:55`: anything past its deadline
  is partitioned out, recorded `LATE`, and never shown.
- Plan 19.1 says the opposite for `P1` ("Shown with its original time; never dropped silently within its own
  occasion window") and asks for a visible note when the alarm is inexact, a reliability guide, and thresholds
  measured on the owner's phones (T13). None of the three exists.
- The one-hour number is the kind of guess 19.1 rules out ("Thresholds are measured, not guessed"). Until T13 is
  measured, a `P1` reminder should not be dropped at all, and a dropped `P3` one should say so where the plan's
  own "not delivered" list would show it.
- B22 (which exact-alarm permission) is the owner's to decide, and T13 needs his phone. The wider window and the
  note are not blocked on either.

## 4. The prayer-time engine has never run on the phone

- `ReminderScheduler.kt:113-115`: `stores.settings.prayerSettings()` is null whenever no place is stored, and
  `PrayerTimes { _, _ -> null }` then replaces the timetable.
- Nothing in the app writes a place: the only writer is `savePrayerSettings` in
  `core/data/src/main/kotlin/com/rafiq/app/core/data/userdata/RoomReminderSettingsStore.kt:39`, called from
  instrumented tests only.
- So no prayer-anchored schedule can ever have a time, and `AdhanPrayerCalculator` is built on every wake and
  never used. The engine itself is in good shape (tests against seven published tables, a whole year for
  Singapore, the polar circles and the date line): leave it alone.
- The fix is the plan-18 settings screen (place, method, Asr, corrections). Until it exists, `prayer_settings` in
  `user.db` is dead weight.

## 5. Prayer times are recomputed on every question

- `core/domain/src/main/kotlin/com/rafiq/app/core/domain/prayer/PrayerTimetable.kt:52-53`: `timeOf` builds all
  five times for the date on every call. `nextOccurrence` calls it once per schedule per candidate day, and
  `occasionWindow` calls it for five prayers across four days for each item.
- Plan 18 asks for the next 30 days cached in `user.db`, refreshed when the date, place, method, correction or
  time zone changes. With up to 8 occasions a day the cost will show on a weak phone.

## 6. The Android glue has no tests

- Covered: everything pure (232 unit tests, and they are good).
- Not covered: `ReminderScheduler` (arming, the intent contract, the ordering between `setQuiet` and `set`),
  `FloatingCounterService` (the window and foreground lifecycle, the refusal path), `MainActivity` routing,
  `CounterTileService`, `DragToMoveLayout`.
- These are where Android's own failures live: a restart, a permission, a delayed alarm. A fake `AlarmManager`
  and a service test would cover the first two on the emulator CI already boots.

## 7. No retention job

- `core/domain/src/main/kotlin/com/rafiq/app/core/domain/userdata/UserSchema.kt` declares a retention class for
  every table; nothing folds or deletes anything. `notification_log` and `tasbeeh_session` grow without limit.
- Plan 13.3 (fold, then delete) is Phase 5, so this is a reminder rather than a defect today.

## 8. The rest of plan 18 and 19.1 that is not built

Deferred by decision 0028; listed so that nothing is lost: the Today screen and the prayer strip; the calculation
method always visible; the plus or minus 30 minute corrections; the Hijri date and its one-day adjustment; the
travel question on a time-zone change (RC-9); the "not delivered" list; the reliability guide; the owner
diagnostics screen.

## 9. One PendingIntent request code for every notification action

- `app/src/main/java/com/rafiq/app/ReminderNotifications.kt:138-158`: every action is
  `PendingIntent.getBroadcast(..., requestCode = 0, ...)`, and the actions are told apart only by the `data` URI
  (`reminder:<tag>:<minutes>`).
- Correct today. One new action that reused a URI would silently take another action's slot. Give each action
  its own request code, or keep a comment saying why the URI has to stay unique.

## Already checked, no change needed

- `docs/DELETION_LIST.md` rows 1 to 28 are all gone from the tree (PR #3 and PR #4).
- The notification channel already follows the language: `ReminderNotifications.kt:44-46` re-creates it with the
  localized name on every post, and Android updates a channel's name from that call.

## Known environment issue (seen 2027-01-01, not caused by the code)

- The `language switch on API 34` job hangs inside `ReactiveCircus/android-emulator-runner` and is then killed
  by the job's 40-minute timeout. Seen twice on 2027-01-01: on the merge commit `2e79f48d` the first attempt hung
  for 30 minutes, and the re-run was still inside the same step after 9 minutes, where a healthy run finishes that
  whole job in under 4 minutes. The same tree passed all five jobs on the branch (run 217), and the other two
  emulator jobs (API 26 and API 35) passed in the same runs.
- Next time: re-run that one job first. If it hangs again, change the API 34 system image or put a retry around
  the emulator step instead of re-running the whole matrix.
