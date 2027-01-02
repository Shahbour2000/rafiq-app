# 0064: one request code for the notification actions

Date: 2027-01-02. Item 9 of `docs/CLAUDE_FIX_LIST_2027-01-01.md`.

- Request code 0 stays: Android keys a `PendingIntent` on action and data too, and the data holds the tag that `notify()` uses and the snooze minutes, so two actions on screen never share one.
- A new action needs its own action string, or its own data; extras alone do not tell two apart.
