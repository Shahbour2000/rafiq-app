# 0039 - Alarm, receivers and notification

Status: proposed, 2026-12-31. Applies to plan section 19 and 19.1; code in `app/src/main/java/com/rafiq/app/Reminder*.kt`.

## Interface text

Chosen by Claude on the owner's instruction of 2026-12-31 to pick simple wording and carry on; his to change.

| Key | Arabic | English |
| --- | --- | --- |
| `reminder_channel` | التذكيرات | Reminders |
| `reminder_title` | وقت الذكر | Time for dhikr |
| `reminder_done` | تم | Done |

## Readings

- **Inexact alarm** (`setAndAllowWhileIdle`), one for the next wake. No permission is added; `USE_EXACT_ALARM` (0007) still waits.
- **Quiet by default.** The channel has low importance: no sound.
- **Wakes** come from the alarm, a restart, a change of clock or time zone, an update, and opening the app.
- **One notification, one answer.** "Done" and a swipe apply to every item in it. A tap opens the app; it is recorded as opened (0045).
- **Window of a fixed time:** one hour, until T13 gives a number.

- **Since when schedules count:** the install. When schedules can be added, each needs its own start.

## Not covered

- Nothing creates a schedule yet, so nothing is shown on a phone today.
- No stored place (no prayer-anchored times), quiet hours or cadence level.
- Asking for `POST_NOTIFICATIONS` (a screen, 0028). Without it, Android 13 and later log `NOT_DELIVERED`.
- Snooze (needs a column), the merged items' names, and the "not delivered" list.
