# 0059 - Running the cadence rule

Status: proposed, 2027-01-01. Applies to plan 19.2 and decision 0013; code in `runCadence` (`core/domain/.../schedule/Cadence.kt`) and `ReminderScheduler.kt`. The rule is the owner's (0013) and its readings are in 0027; this only runs it.

## Readings

- **It runs after each wake,** because the wake records what was ignored. A level lasts at least 14 days, so a move judged before that would stand for two weeks. The new level counts from the next wake.
- **Nothing is written until something moves.** Until then the first level counts from the install day (0027).
- **The log read** goes back 28 days, the longest window.

## What changes on a phone

Nothing that can be seen today. The level only sets the daily cap (6, 8 or 11 notifications), and only three reminders can be turned on.

## For the owner, later

When the prayer-anchored occasions of levels 1 and 2 are built (0027, "Not covered"), a higher level will make Rafiq speak more without being asked. 0013 allows it; whether such an occasion must also be turned on by the user is to be settled in that item, against the calm principle (0012).

## Interface text

None.
