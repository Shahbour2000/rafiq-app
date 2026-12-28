# 0026 - Readings behind merging, limits, quiet hours and snooze

Status: proposed, 2026-12-28. Applies to plan section 19 and decision 0013; code in `core/domain/.../schedule`.

Where section 19 says 8 a day and 2 an hour, decision 0013 wins: the ceiling is the essential occasions plus three.

- **Slot.** A slot opens at its first item and takes what is due within the next ten minutes. The notification comes at the title item's time, so the others move by ten minutes at most.
- **Budgets.** The ceiling counts notifications; the contextual allowance counts items, merged or not. P4 and P5 are contextual; P2 and P3 are essential and never charged.
- **Hourly ceiling.** 0013 gives no number for it. Proposed: 2. A day is the calendar day; an hour is any sixty minutes.
- **The user's own reminders (P1).** Neither essential nor contextual in 0013. Proposed: they count toward the ceiling and are never dropped by it, since the user asked for them. Lower classes give way.
- **Once per occasion per day.** A schedule now carries its occasion key.
- **Quiet hours** start at their first minute and end before their last. A catch-up item moves to the end.
- **Snooze** does not count toward a ceiling: the user asked for it.

Not covered yet: the same text at most once in four hours (needs the collection's texts at delivery), manual overrides (rule 4, needs storage) and dropping a late item outside its occasion window (19.1, thresholds are measured).
