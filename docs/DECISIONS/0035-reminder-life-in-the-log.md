
# 0035 - After a reminder is shown

Status: proposed, 2026-12-30. Landed as `5d1169e`. Applies to plan sections 19 and 19.2; code in `core/domain/.../schedule/ReminderRunner.kt`. No migration: the log's columns already hold all of it.

- **One wake, saved.** `ReminderRunner` reads the stored schedules and the log, posts through `ReminderNotifier`, then saves. Posted before saved, so a stop in between repeats a reminder rather than losing it.
- **Refused by the system** (no permission, for example): logged as `NOT_DELIVERED`, a new value of `DropReason`, not as shown, so it is no evidence for the cadence. It is not tried again.
- **Ignored:** shown, no interaction, and its occasion window, counted from when it was shown, has ended. A snooze is an interaction. A deleted schedule has no window, so its rows are left as they are.
- **Done stays done.** A tap after "ignored" replaces it. A row never shown takes no answer.

Not covered:
- Leaving out days the user was away (19.2): nothing records absence yet.
- A row older than the days a wake reads stays without an outcome.
- Snoozing: the return time has no column, so it needs a migration.
- Keeping the cadence level between runs: no place to store it yet.
