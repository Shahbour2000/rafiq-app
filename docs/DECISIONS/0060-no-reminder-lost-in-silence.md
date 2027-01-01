# 0060 - No reminder lost in silence

Status: proposed, 2027-01-02. Applies to plan 19.1 and item 3 of `docs/CLAUDE_FIX_LIST_2027-01-01.md`; code in `ReminderWake.kt`, `Snooze.kt`, `EssentialReminders.kt` and `RemindersScreen.kt`. The one-hour window, the alarm and the manifest are unchanged (B22, T13).

## Readings

- **One of the user's own (P1) does not expire.** It is shown however late, with its own time. It gives way when a later day of the same schedule comes, and is then logged `LATE`.
- **Several late ones are one notification,** so a phone that was off does not come back with a burst.
- **Quiet hours still hold.** One that arrives late into them waits for their end. One whose own time is inside them is silenced as before.
- **The "not delivered" list** is on the reminders screen until the Today screen exists (0028). It holds `LATE` and `NOT_DELIVERED` of today and yesterday only: no count, no badge, no notification (0012).

## Not covered

- The wake looks back two days (0033). On a phone off longer, what is older has no row; for a daily reminder a later one has replaced it.
- Every essential reminder is P1 today. If the owner makes them P3 (item 1 of the list), they expire again and appear in the list.

## Interface text

| Key | Arabic | English |
| --- | --- | --- |
| `reminders_not_delivered` | تذكيرات لم تصل | Reminders that did not arrive |
| `reminders_not_delivered_today` | %1$s: %2$s | %1$s: %2$s |
| `reminders_not_delivered_yesterday` | %1$s: أمس %2$s | %1$s: yesterday %2$s |

The wording is provisional; the owner writes the final one.
