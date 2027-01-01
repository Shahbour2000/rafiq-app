# 0054 - Every control is named and at least 48 dp

Status: proposed, 2027-01-01. Applies to plan sections 16 (accessibility) and 25 (quality table); code in `app/src/androidTest/java/com/rafiq/app/AccessibleControlsTest.kt`.

## The problem

The plan asks for 48 dp targets and TalkBack labels in both languages; nothing checked either. Material's text button draws 40 dp high and only reserves 48 around it.

## Readings

- **The layout size is measured,** not the touch bounds: Compose widens those by itself, so a check of them always passes.
- **A name is the control's text or content description.** How TalkBack reads it aloud is still checked by hand (plan 25).
- **The text buttons are made 48 dp high** (reminder times, notification settings, the floating counter's dialog). Their space was already reserved, so nothing moves.

## Not covered

The Library (it needs the content fixture, and the links inside an attribution are text), the floating window and the tile, which are not Compose screens, and font scaling to 200 percent.
