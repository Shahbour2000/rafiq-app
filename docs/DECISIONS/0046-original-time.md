# 0046 - The time on a reminder

Status: proposed, 2026-12-31. Applies to plan section 19.1 ("shown with its original time"); code in `ReminderNotifications.kt`.

## Why

The alarm is inexact (0039), so a reminder can arrive late. The phone stamped it with the time it arrived.

## Readings

- **The time shown is the one it was due**, of the item that gives the title (0044). The phone draws it, in its own format.
- **Every class**, not only the user's own.
- **A return from a snooze** shows the first time, as it is the same reminder (0043).
- **A time moved by hand into quiet hours** shows the chosen time; the note under it says why it came later (0034).

## Not covered

- The banner saying the alarm is inexact (19.1, a screen) and exact alarms (B22).
