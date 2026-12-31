# 0043 - Snooze on the reminder notification

Status: proposed, 2026-12-31. Applies to plan section 19 (snooze); code in `Snooze.kt`, `ReminderRunner.kt`, `ReminderWake.kt` and `ReminderNotifications.kt`.

## Interface text

Chosen by Claude on the owner's standing instruction; his to change.

| Key | Arabic | English |
| --- | --- | --- |
| `reminder_later` | لاحقًا | Later |
| `reminder_snooze_ten` | %1$d دقائق | %1$d min |
| `reminder_snooze_thirty` | %1$d دقيقة | %1$d min |
| `reminder_snooze_hour` | ساعة | 1 hour |

## Readings

- **Two taps.** A notification holds three buttons at most, so "Later" swaps them, silently, for the three times. "Done" is not among them; swiping still dismisses.
- **Twice at most.** The notification that comes back the second time has no "Later". The plan's "dismissed without comment" is read as that: nothing more is offered and nothing is said.
- **What was shown together is snoozed together.**
- **The return is the same reminder:** same row, same first shown time. It counts toward no ceiling (0026) and does not change the delivery figures (0036).
- **Quiet hours at the return:** one that may catch up waits for their end; any other is let go.
- **Too late:** the window of 0037 and 0039 is counted from the time asked for. Past it, the reminder is let go.
- **Turned off meanwhile:** it does not come back. A new time for the schedule does not cancel a pending return.
- **A return the system refuses** is let go; the row keeps that it was shown once.
- **The alarm is inexact** (0039), so a return can be some minutes late.

## Storage

`user.db` 4 to 5 adds `notification_log.snoozed_until`, null for every older row. It is stored, not carried by the alarm, so a restart does not lose it.

## Not covered

- A chosen default length (plan 13).
