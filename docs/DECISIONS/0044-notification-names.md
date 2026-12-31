# 0044 - Occasion names on the reminder notification

Status: proposed, 2026-12-31. Applies to plan section 19 (conflict resolution, rule 1); code in `NotificationPlan.kt` and `ReminderNotifications.kt`.

## Interface text

No new string. The names are those of the reminders screen (0040); `reminder_title` (0039) stays for a reminder without a name of its own.

## Readings

- **The title** is the occasion of the highest class, then the earliest. The others follow, one a line; collapsed, the phone shows the first line.
- **A moved reminder's note** (0034) comes after the list.
- **The names show on the lock screen** as far as the phone's own settings let notification text show. They name a time of day, nothing about the user.
- **A notification left from before the update** keeps the general title when "Later" is tapped.

## Not covered

- Names for reminders the user writes himself; none can be written yet.
