# 0034 - Storing schedules, the reminder permissions, and moved times in quiet hours

Status: points 1 to 5 decided by the owner, 2026-12-30; the readings below are **proposed**. Applies to plan sections 8, 13.2, 19.

## Decided

1. A `user.db` migration for the schedules and the changes made by hand: code only, not run, nothing deployed.
2. `RECEIVE_BOOT_COMPLETED` and `POST_NOTIFICATIONS` are added. This replaces "`POST_NOTIFICATIONS` is not requested" in 0017.
3. A reminder moved by hand into quiet hours is not cancelled: it appears like any other, with a short note that it was moved because of quiet hours. This replaces the quiet-hours reading of 0032.
4. `tools/build_content.py` is not changed: the licence and English-translation requirements stay (0014, 0022). English content is a later item.
5. The Phase 1 texts go to the owner for review (`docs/reviews/PHASE1_TEXTS.md`).

Working rules from the same day: name the plan item before starting and the layer before a patch; no database write without a migration; logic in the domain, not the interface; no new text without a translation key; no extra permission; every decision recorded here.

## Readings

- **When a moved time in quiet hours appears.** At the end of quiet hours, so that nothing is shown inside them (plan 19) and the note is true. Showing it at the chosen time would be the other reading.
- **Only a day moved by hand** gets this. A schedule edited to a time inside quiet hours follows its "catch up" mark as before.
- **The note** is the string `reminder_moved_for_quiet`; the domain marks the item (`heldForQuiet`). Nothing posts a notification yet.
- **Tables.** `schedule` (class B) holds the rule in its own columns, one rule a schedule; plan 8 names a separate `schedule_rule`. `schedule_override` is class A1, a temporary exception (13.1). Quiet hours are not stored yet.
- **A fixed time** is kept to the minute. Deleting marks the row, and a schedule's day changes go with it.
- **Permissions** are declared only. Nothing asks for `POST_NOTIFICATIONS` at run time (that needs a screen, 0028) and no receiver uses the other. `USE_EXACT_ALARM` (0007) is not added.
