# 0029 - Readings behind the notification log

Status: proposed, 2026-12-28. Applies to plan sections 8, 13.2, 19 and 22; code in `core/domain/.../schedule/ReminderLog.kt` and `core/data/.../userdata`.

The plan gives: schedule id, planned time, shown time, outcome, suppression reason.

- **Added:** the priority class and the planned date, because the cadence rule reads them and the schedule can change later; the snooze count, for the limit of two.
- **One row a reminder**, keyed by schedule and planned time. Items merged into one notification have a row each.
- **Outcome** is done, dismissed or ignored. Snoozes are counted, not an outcome.
- **A suppressed reminder** has a reason and no shown time, and is no evidence for the cadence.
- **Pre-migration copy** (plan 22): `user.db.before-migration`, deleted by the next launch that finds the migration done. Restoring from it is not automatic. It sits with the databases, which the backup rules exclude.

The rules that fill the log: 0035 (`5d1169e`), which adds the suppression reason `NOT_DELIVERED`. Not written yet: the alarms and notifications that call them, and the 90-day fold-then-delete job (Phase 5).
