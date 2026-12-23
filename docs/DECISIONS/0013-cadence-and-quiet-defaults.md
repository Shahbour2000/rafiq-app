# 0013 - Cadence, the essential occasions, and the quiet re-offer

Status: decided by the owner, 2026-12-23. Applies to plan 12.4 and 19, and to `shared/contracts/docs/NOTIFICATION_POLICY.md`. Supersedes the open questions in `docs/DECISIONS/0012`.

Principle quoted by the owner: **خير الأعمال أدومها وإن قل** - the best deeds are the steadiest, even if few.

## 1. The daily mood question re-offers itself, calmly

- It **is** offered again after a skip. The old growing-interval rule (three skips, wait three days; six skips, wait seven) is deleted: it turned a skipped question into a schedule.
- It is offered **only inside the app**, on the screen the user is already on. It is never a notification and never a push, so it cannot chase anyone.
- At most once a day, with **the same quiet wording every time**. No count of skips, no "you skipped", no "you haven't answered", no dot, no badge, no escalation in tone.
- Skipping is a complete answer. It is never referenced afterwards.
- It respects quiet hours and the daily cap like everything else.
- One tap turns it off, and off is final until the user turns it back on.

## 2. The essential adhkar occasions are the baseline, outside the AI budget

- **Essential occasions:** morning, evening, and before sleep. Three, as the baseline of the app.
- Their times are **dynamic per user**: driven by his own routine and activity (the learned wake and rest windows, prayer anchors, the day's shape), not by three fixed clock times.
- They are **not counted inside the AI's contextual allowance**. The AI gets its own budget: **three contextual items a day and one an hour by default**, and the user can raise that.
- The user still has one overall daily and hourly ceiling that covers everything, so he never has to add two budgets in his head. The default overall ceiling is the essential baseline plus the AI allowance; the user can lower or raise it.

## 3. Cadence follows consistency, and easing off is the default

The app may show more of the essential occasions to a user who keeps up, and fewer to a user who falls away. It is a small, explicit, documented rule, never something that emerges from the code by accident.

**The signal** (local only, from data already collected; no new collection, nothing sent anywhere):

- `completion` = reminders marked done divided by reminders shown, for the essential occasions, over the window.
- `dismissal` = reminders dismissed or ignored divided by reminders shown, same set, same window.
- Only windows with at least ten essential reminders shown count. A quiet week is not evidence of anything.

**The daily question is not a signal at all.** Its answers, its skips and its unanswered days are excluded from the
computation entirely. Section 1 says a skip is a complete answer that is never referenced, and a signal that reads
the answer rate would contradict that: skipping an optional question would quietly lower a cadence, which is the
punishment this whole record exists to prevent. Skipped and unanswered are both neutral, they are not counted, they
are not stored as a cadence input, and a user who skips the question every single day never moves a level in either
direction. The final signal set is exactly two ratios: `completion` and `dismissal`, both over reminders only.

**The levels** (internal; never shown to the user in any form):

| Level | Essential occasions a day |
| --- | --- |
| 0 (default, and the floor) | 3: morning, evening, before sleep |
| 1 | 5: adds two prayer-anchored occasions |
| 2 (ceiling) | up to 8: adds adhkar after each prayer |

**Raising.** One level, at most once every 14 days, when over the last 14 days with at least ten essential reminders shown: `completion` is at least 70% and `dismissal` is at most 15%. Nothing about the daily question enters this test.

**Easing.** One level, at most once every 14 days, when over the last 14 days with at least ten essential reminders shown: `completion` is below 35% or `dismissal` is above 40%. Never below level 0. After an easing, the raise window doubles to 28 days, so the app cannot oscillate around a threshold.

**Absence is not a signal.** If nothing was shown for 21 days, the level stays where it is. A phone left alone for a month is not a user who fell away.

### The numbers are proposed defaults, not his decisions

Every number above - the 14-day window, the 28-day window after an easing, 70% completion, 15% and 40% dismissal,
35% completion, the ten-show minimum and the 21 days of silence - is **an implementation proposal by the engineer,
not a decision by the owner.** What he decided is the shape: gradual up when the user is consistent, gentle down
when it drops, never punitive, never visible. The numbers are starting values to be tuned against real use, and
they are recorded here as adjustable so that no later document cites them as something he chose.

**Prohibitions, absolute:**
- The level is never surfaced: no streak, no score, no level number, no progress ring, no "best week".
- A drop never produces a message. No "we miss you", no "it has been a while", no re-engagement notification of any kind.
- The wording of a reminder never depends on the level. Level 2 does not sound more insistent than level 0; there are simply more occasions.
- The rule cannot lower the cadence because of a skipped question alone, and it cannot raise it because of a notification being tapped quickly.

## 4. Why this shape

The owner's principle is that the best deeds are the steadiest. A cadence that grows with demonstrated consistency is the honest reading of that: it follows the user's own rhythm instead of prescribing one. Easing off protects the user who is away from being met by a wall of unread reminders on return, which is the surest way to make an app feel like a debt. Keeping the level invisible keeps it from becoming a score.

## 5. Tests this creates

- The mood question appears at most once a day, only in-app, with identical wording on the first offer and after five skips; no string or screen can mention a skip count.
- The essential occasions are not charged to the AI allowance: with the AI allowance at zero, morning, evening and before sleep still appear.
- The AI allowance defaults to three a day and one an hour and is raisable by the user.
- The cadence rule moves at most one level per window, never below 0 or above 2, and does not move on a window with fewer than ten shown reminders or after 21 days of silence.
- A user who skips the daily question every day, while completing or dismissing reminders as usual, moves levels exactly as a user who answers every day would: the question contributes nothing to the signal, and a test asserts the two produce identical levels from identical reminder data.
- No UI string exists for a level, a streak or a return message; a UI test enumerates the screens and fails if one appears.
