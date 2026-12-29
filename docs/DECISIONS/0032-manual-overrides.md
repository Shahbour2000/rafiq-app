# 0032 - Manual changes to a reminder

Status: proposed, 2026-12-29. Applies to plan section 19, rule 4; code in `core/domain/.../schedule`.

"A manual override (edit, skip today, change time) always beats a rule and beats an AI change."

- **Skip today and change time** are a `DayOverride`: one schedule, one day, and either no time or the local time chosen instead. The engine applies it on top of the rule, so it beats whatever wrote the rule. The last one for a day stands.
- **Edit** is a change to the schedule's own data. Whatever stores it gives the schedule class P1.
- **A moved time is P1 for that day**, because P1 is "created or edited by hand": no ceiling drops it and it is not charged to the contextual allowance.
- **The day** is the day of the rule's own time (for an anchored rule, the prayer's day). The new time is on that day or the next.
- **A change does not bring a reminder back**: a schedule that is off, or does not run that day, stays quiet.
- **A moved time holds even where the prayer's time is not known**: the user chose a clock time.

Kept from section 19, and worth the owner's look:

- **Quiet hours still apply to a moved time** ("during quiet hours nothing is shown"): moved into them, it is dropped unless the schedule catches up.
- **Once per occasion per day still applies**: a reminder already shown and then moved later that day is not shown again.

Not here: storing the changes (a new table in `user.db`, so a migration, which waits for the owner), and any screen (0028).
