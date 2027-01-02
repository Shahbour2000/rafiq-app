# 0063: tests for the Android glue

Date: 2027-01-02. Item 6 of `docs/CLAUDE_FIX_LIST_2027-01-01.md`.

## Decision

- The tests are instrumented (`app/src/androidTest`) and run on the CI emulators. No new dependency.
- `ReminderScheduler` takes its stores, its alarm and the install time as constructor arguments, with the same values as before as defaults. `Alarms` is the two calls of `AlarmManager` it uses. This is the only change outside the tests, and it changes no behaviour.
- The floating counter is started from `MainActivity` as its button does. The overlay is allowed with `appops` for the test and reset after it.
- The tile is added to Quick Settings and clicked with `cmd statusbar`, so the system binds and calls the service.

## Not covered

- Below Android 10 the window is not looked for, only the service.
- The close button in the floating window and in its notification.
- The text and count the tile shows.
- The later choices (`LATER`) and what a notification looks like after them.
- The way from the floating counter's explanation to the system settings and back.
