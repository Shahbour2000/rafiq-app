# 0042 - Quiet hours on the reminders screen

Status: proposed, 2026-12-31. Applies to plan section 19; code in `QuietHoursSetting.kt` and `RemindersScreen.kt`.

## Interface text

Chosen by Claude on the owner's standing instruction; his to change.

| Key | Arabic | English |
| --- | --- | --- |
| `reminders_quiet` | ساعات الهدوء | Quiet hours |
| `reminders_quiet_explain` | لا تصلك تذكيرات في هذه الساعات. | No reminders arrive during these hours. |
| `reminders_quiet_from` | من: %1$s | From: %1$s |
| `reminders_quiet_to` | إلى: %1$s | Until: %1$s |
| `reminders_in_quiet` | هذا الوقت داخل ساعات الهدوء، فلن يظهر التذكير. | This time is in quiet hours, so the reminder will not show. |

## Readings

- **Off by default**, as before. 23:00 to 06:00 is only what is shown first.
- **Off keeps the times:** the cleared row is read back (`lastQuietHours`), without a new column.
- **The plan's rule is unchanged:** a fixed-time reminder inside quiet hours is dropped, the user's own too. The screen says so under it.
- **A start equal to the end** would be quiet for no time, and is not saved.
- **Changing the hours** wakes once under the old ones first, so a reminder they silenced does not show late.

## Not covered

- A different set for some days, and modes.
