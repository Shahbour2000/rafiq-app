# 0037 - The occasion window of a prayer-anchored reminder

Status: proposed, 2026-12-30. Applies to plan section 19.1; code in `core/domain/.../schedule/OccasionWindow.kt`.

The plan gives one window without a number: a prayer-anchored reminder is shown until the next prayer starts. `occasionWindow` is that rule; the other windows are a length the caller gives, since none is fixed before T13.

## Readings

- **Next prayer** is the first of the five to start after the reminder's time, so one set before a prayer ends at that prayer. Sunrise is not one of them, so a Fajr reminder lasts until Dhuhr.
- **Which reminders.** Those whose rule is anchored to a prayer, whatever their class, also when the day was moved by hand.
- **Unknown times.** With no later prayer known, the given length applies.

Not covered: the lengths for fixed times, and a window the user edits (needs storage and a screen).
