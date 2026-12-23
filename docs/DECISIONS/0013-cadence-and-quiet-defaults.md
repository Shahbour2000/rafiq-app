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
- `answers` = the daily question answered divided by the days it was offered, same window.
- Only windows with at least ten essential reminders shown count. A quiet week is not evidence of anything.

**The levels** (internal; never shown to the user in any form):

| Level | Essential occasions a day |
| --- | --- |
| 0 (default, and the floor) | 3: morning, evening, before sleep |
| 1 | 5: adds two prayer-anchored occasions |
| 2 (ceiling) | up to 8: adds adhkar after each prayer |

**Raising.** One level, at most once every 14 days, when over the last 14 days with at least ten essential reminders shown: `completion` is at least 70%, `dismissal` is at most 15%, and the daily question was answered at least twice in the last seven days when it was offered.

**Easing.** One level, at most once every 14 days, when over the last 14 days with at least ten essential reminders shown: `completion` is below 35% or `dismissal` is above 40%. Never below level 0. After an easing, the raise window doubles to 28 days, so the app cannot oscillate around a threshold.

**Absence is not a signal.** If nothing was shown for 21 days, the level stays where it is. A phone left alone for a month is not a user who fell away.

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
- No UI string exists for a level, a streak or a return message; a UI test enumerates the screens and fails if one appears.
