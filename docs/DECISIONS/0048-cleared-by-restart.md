# 0048 - A reminder a restart cleared

Status: proposed, 2027-01-01. Applies to plan section 19.2 (ignored notifications); code in `ReminderRunner.kt`, `ReminderLog.kt` and `ReminderScheduler.kt`.

## The problem

A restart empties the status bar. A reminder shown before it and not yet answered cannot be answered any more, and was counted as ignored. The plan excludes days the phone was off from the count.

## Readings

- **What was shown before the last start and has no answer** gets the outcome `CLEARED`, whether or not its window has ended. Rows do not say when the phone went off, so one whose window ended while it was still on, with no wake in between, is cleared too. The doubt goes to the user.
- **It is no evidence** for the cadence rule, not even as shown.
- **It is not shown again.** Posting it after a restart would be the app speaking twice.
- **A snoozed one** still comes back after a restart, as before.
- **When the phone started** is the clock minus the time since start, sleep included. A clock moved forward can only clear more, never count more as ignored.

## Storage

No migration: `outcome` holds the name as text, and `CLEARED` is a new name. A build older than this one cannot read such a row and would stop refreshing reminders; the same was true of `OPENED` (0045). Android lets an older build be installed over a newer one when the version code is the same.
