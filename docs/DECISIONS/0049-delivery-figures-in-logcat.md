# 0049 - Delivery figures a debug build writes

Status: proposed, 2027-01-01. Applies to plan section 19.1 (owner diagnostics) and test T13; code in `DeliveryReport.kt` and `ReminderScheduler.kt`.

## The problem

T13 is measured on the owner's phones, and nothing there could read the log. The diagnostics screen waits for the design (0028).

## Readings

- **Until the screen exists**, a debuggable build writes the figures of 0036 to logcat after each wake, under the tag `RafiqDelivery`: the last 14 days by priority class, and the standby bucket on Android 9 and later.
- **Only a debuggable build.** A release build writes nothing.
- **Counts and delays only.** No occasion, text, place or time of a single reminder.
- **Nothing leaves the phone.** It is read over a cable with `adb logcat -d -s RafiqDelivery`.
- **Not covered:** exact-alarm access (none is asked for, B22), the number scheduled and the last re-arm time.

## How the owner reads it

Every wake writes the lines, so run the command soon after a reminder; logcat keeps only the recent ones. Opening Rafiq also writes them, but it moves the app to the active bucket, so the bucket on that line is always 10. Read the bucket from a reminder's wake, without opening the app first.

## Limits of the figures

Fixed times have a one-hour window until T13 sets a number (0039), so a later arrival counts as "too late", not as lateness.

## Storage

Nothing stored changes.
