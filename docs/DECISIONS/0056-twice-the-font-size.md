# 0056 - The screens at twice the font size

Status: proposed, 2027-01-01. Applies to plan sections 16 (accessibility) and 25 (quality table); code in `app/src/androidTest/java/com/rafiq/app/AccessibleControlsTest.kt`.

## The problem

The plan asks for font scaling to 200 percent; 0054 left it unchecked.

## Readings

- **The system's own font size is set** to 2.0 for the test and put back after it, so the activity meets it as on a phone.
- **Cut means cut at the bottom:** a text given less height than its lines need. Overflow in width is not judged; Compose's report of it is not dependable.
- **The counter, which does not scroll, must show its number and button.** The other screens scroll, so there a control only has to keep its name and size.

## Not covered

The Library, the floating window and the tile. Whether a screen looks right at this size is still checked by eye.
