# 0040 - Reminders screen and the notification permission

Status: proposed, 2026-12-31. Applies to plan sections 19 and 19.1 and decision 0013; code in `RemindersScreen.kt` and `EssentialReminders.kt`.

## Interface text

Chosen by Claude on the owner's instruction to pick simple wording and carry on; his to change. The title and the Shell button reuse `reminder_channel`.

| Key | Arabic | English |
| --- | --- | --- |
| `reminders_explain` | يذكّرك رفيق بتنبيه هادئ في الوقت الذي تختاره. | Rafiq reminds you with a quiet notification at the time you choose. |
| `reminders_morning` | أذكار الصباح | Morning adhkar |
| `reminders_evening` | أذكار المساء | Evening adhkar |
| `reminders_sleep` | أذكار النوم | Before sleep |
| `reminders_time` | الوقت: %1$s | Time: %1$s |
| `reminders_blocked` | تنبيهات رفيق متوقفة على هذا الهاتف. | Notifications are off for Rafiq on this phone. |
| `reminders_open_settings` | فتح الإعدادات | Open settings |

## Readings


- **All three start off.** Whether the occasions should start on is still the owner's open product decision (0012); this screen does not decide it.
- **Suggested times** (07:00, 17:00, 22:00) are shown until the user picks his own; turning one on stores what is shown. Nothing is stored before he turns one on or picks a time.
- **A chosen time is class P1**, his own reminder. After-prayer reminders wait for a stored place.
- **The permission** is asked for when a reminder is turned on, not at first launch. A refusal keeps the reminder; one line and a settings button say why nothing will show.
- **A schedule counts from when it was last saved** (`updated_at`), so turning on 07:00 at 07:20 starts tomorrow. This settles the open point of 0039.
- **The time picker** is the system's.

## Not covered

- Days of the week, quiet hours, cadence level, snooze, after-prayer reminders.
