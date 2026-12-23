# Notification policy (decision 0013)

What the app may say, how often, and how the allowance changes. Enforced by the schedule engine and checked by tests, not left to wording.

## Two budgets, one ceiling

| Budget | Default | Who can change it |
| --- | --- | --- |
| Essential adhkar occasions (morning, evening, before sleep, plus the prayer-anchored occasions a higher cadence adds) | 3 a day at level 0 | The cadence rule below, never the AI |
| AI contextual items | 3 a day, 1 an hour | The user, by raising it |
| Overall ceiling (everything, both budgets) | essential baseline + AI allowance | The user, lower or higher |

The essential occasions are never charged to the AI allowance. With the AI allowance at zero, the three essential occasions still appear.

The times of the essential occasions are dynamic per user: the learned wake and rest windows, the prayer anchors and the day's shape. They are not three fixed clock times.

Quiet hours apply to everything: during them nothing is shown, and an item due inside the window is dropped unless the user asked to catch up, in which case one merged notification appears when the window ends.

## The cadence rule

Signal, computed on the device from `interaction_event` rows already collected (actions `shown`, `done`, `snoozed`, `dismissed`, `ignored`). **The daily question is not part of the signal**: its answers, skips and unanswered days are excluded, so skipping an optional question can never move a level. Nothing is sent anywhere for this.

- `completion` = `done` / `shown`, essential occasions, over the window.
- `dismissal` = (`dismissed` + `ignored`) / `shown`, same set, same window.
- A window with fewer than ten essential reminders shown does not move the level.

| Level | Essential occasions a day |
| --- | --- |
| 0 - floor and default | 3: morning, evening, before sleep |
| 1 | 5: adds two prayer-anchored occasions |
| 2 - ceiling | up to 8: adds adhkar after each prayer |

- **Raise one level**, at most once per 14 days: over the last 14 days, at least ten shown, `completion` >= 0.70 and `dismissal` <= 0.15.
- **Ease one level**, at most once per 14 days: over the last 14 days, at least ten shown, `completion` < 0.35 or `dismissal` > 0.40. Never below 0.
- **After an easing**, the raise window is 28 days, so the level cannot oscillate.
- **21 days with nothing shown**: the level does not move. Silence is not absence of practice, it is absence of evidence.
- The level is stored locally as one integer and is never rendered, logged to the server, or included in a digest.

**These numbers are proposed implementation defaults, not the owner's decisions.** The shape he set is: gradual up when the user is consistent, gentle down when it drops, never punitive, never visible. The window lengths, the percentages and the ten-show minimum are starting values to tune against real use.

## The daily question

- Offered at most once a day, inside the app only, never as a notification.
- Identical wording on every offer; skipping is a complete answer and is never referenced.
- Turning it off is one tap and final until turned back on.

## Prohibitions (checked, not merely intended)

1. No string may render a level, a streak, a score, a count of skipped days or a "best" anything.
2. No re-engagement message exists in the codebase: no "we miss you", no "it has been a while", no summary of what was missed.
3. Reminder wording does not vary with the level.
4. The AI allowance cannot exceed the user's overall ceiling, and no AI proposal may raise either.
5. No cadence input may be derived from the daily question: a skipped or unanswered question is neutral and must not move a level.
