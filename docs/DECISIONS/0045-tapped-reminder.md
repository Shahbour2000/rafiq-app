# 0045 - A tap on a reminder

Status: proposed, 2026-12-31. Applies to plan section 19.2 (the definition of an ignored notification); code in `ReminderRunner.kt`, `ReminderNotifications.kt` and `MainActivity.kt`. Changes one reading of 0039 and adds to 0029.

## Why

19.2 calls a notification ignored when it received no tap, dismissal or other interaction. A tap recorded nothing, so a reminder the user opened was later counted as ignored.

## Readings

- **A fourth outcome, `OPENED`.** It is neither done nor dismissed: the cadence rule sees it as shown and nothing more.
- **It never replaces an answer.** "Done" or a swipe afterwards replaces it. It replaces "ignored" when the tap comes late.
- **The notification stays** after the tap, so it can still be answered.
- **While the three snooze times are offered**, a tap records `OPENED`; choosing a time afterwards clears it.
- **The activity is exported** (it is the launcher), so another app could send it this intent. All it could do is mark a shown reminder as opened, and it would have to know its id and exact time.

## Storage

No migration: the outcome is stored by name in `notification_log.outcome`.

## Not covered

- Excluding days when the user was recorded as absent (19.2): nothing records absence yet.
