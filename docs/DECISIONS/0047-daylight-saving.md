# 0047 - Daylight-saving days

Status: proposed, 2026-12-31. Applies to plan section 19 (time-zone, date and daylight changes); code in `LocalTimes.kt`, `ScheduleEngine.kt` and `NotificationPlan.kt`. Changes one reading of 0025.

## Readings

- **A time the clock skips** is due at the first minute after the gap, as the plan says. 0025 had it move by the length of the gap: 00:30 came at 01:30, now at 01:00.
- **It covers** a fixed time, a time moved by hand and the end of quiet hours.
- **A repeated time** is due once, the first time. Unchanged.
- **The end of quiet hours in a repeated hour** is the first one still ahead. It could be computed in the past, which would have armed the alarm for a time already gone.
- **Prayer times** are instants from the calculator and are not affected.

## Storage

Nothing stored changes.
