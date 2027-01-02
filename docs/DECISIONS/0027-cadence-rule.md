# 0027 - Readings behind the cadence rule

Status: proposed, 2026-12-28. Applies to decision 0013; code in `core/domain/.../schedule/Cadence.kt`. The shape is the owner's; the numbers stay the proposed defaults of 0013.

- **Window.** The days before today. Today is not over, so it is not judged.
- **A level lasts a whole window** before it can move, counted from the install day at first. A new install cannot move up on its first few days.
- **After an easing** the next rise needs 28 days, judged over all 28. Easing again still needs 14.
- **Silence.** If nothing was shown in the last 21 days, nothing moves.
- **Essential occasions** are the P2 and P3 reminders. Snoozes count neither way. (Replaced by 0066: the essential ones are P1, and the rule judges the smart P2 and P3 reminders.)

Not covered: which schedules each level switches on (settings, not written) and where the events come from (the notification log, which needs a migration).
