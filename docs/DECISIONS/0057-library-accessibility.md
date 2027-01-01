# 0057 - The Library in the accessibility walk

Status: proposed, 2027-01-01. Applies to plan sections 16 (accessibility) and 25 (quality table); code in `app/src/androidTest/java/com/rafiq/app/AccessibleControlsTest.kt`. Closes the Library gap of 0054 and 0056.

## Readings

- **Synthetic content,** the same fixture as the Library's own test; its rule moved to `LibraryTestSupport.kt` so both use it.
- **Only the rows that open a list are measured.** A web address inside an attribution is a run of text, exempt from the 48 dp size.
- **One collection is opened** and its texts are checked for cuts.

## Not covered

The lists by context, which are drawn by the same code, real texts and their lengths, and the floating window and the tile.
