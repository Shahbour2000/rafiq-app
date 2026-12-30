# 0033 - What happens when the app wakes for reminders

Status: proposed, 2026-12-30. Applies to plan section 19 and 19.1; code in `core/domain/.../schedule/ReminderWake.kt`.

An alarm, a restart and a change of clock or time zone are one case: `wakeReminders` decides again from the schedules and the notification log. It gives what to show now, the rows to save and the next time to wake. It changes nothing itself.

## Readings

- **Late.** A reminder is shown up to its window after its time, and logged as `LATE` after that (a new value of `DropReason`; the column is text, so no migration). The window is given by the caller: the plan sets no number before T13.
- **Late ones take no place** under a ceiling.
- **Delivered into quiet hours:** nothing is shown. An item marked "catch up" is held to their end and its window starts over there; the others are logged as `QUIET_HOURS`.
- **Once a day holds across a change of time zone** and a time moved after it was shown.
- **Look-back.** Two days. What is older is let go without a row; a row that was never shown is no evidence for the cadence.
- **New schedules.** Nothing due before the schedules took effect counts as missed.

## Not covered

- Coming back from a snooze: the log keeps the count, not the time.
- "Not delivered" for P1 on the Today screen (design, 0028), and dropping a contextual item when its context ends (Phase 3).
- The same text at most once in four hours.
- Android: the alarm, the boot and time-change receivers, the permissions and the notification itself.
