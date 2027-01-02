# 0067: retention folds, then deletes

Date: 2027-01-02. Item 7 of `docs/CLAUDE_FIX_LIST_2027-01-01.md`; plan 13.2 and 13.3. Proposed.

- After 90 days `notification_log` rows are counted into `reminder_history` (schedule, class, weekday, half hour, Ramadan, result) and ended `tasbeeh_session` rows into `tasbeeh_total`, checked and deleted in one transaction a table, which makes `fold_log` unneeded; it runs on each wake.
- Not covered: recency weighting (no formula yet, and merged counts cannot be weighted afterwards), `completion` and `schedule_override`, the count of rows left waiting, and a phone clock set far ahead, which folds recent detail early. Ramadan is the Umm al-Qura month.
