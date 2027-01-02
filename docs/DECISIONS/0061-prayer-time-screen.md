# 0061 - The prayer-time screen, first part

Status: proposed, 2027-01-02. Applies to plan 18 and item 4 of `docs/CLAUDE_FIX_LIST_2027-01-01.md`; code in `PrayerSetup.kt` and `PrayerScreen.kt`. Asked for on 2027-01-02, ahead of the app's design (0028).

## Readings

- **The place is typed as coordinates.** The plan's other two ways are left out: a bundled city list needs a sourced data set, and GPS needs a permission, which is the owner's to approve.
- **No method is preselected.** Suggesting one from the country is not built, and the times depend on it. Asr starts at the majority's.
- **The day's times are shown on this screen,** with the method's name, until the Today screen exists.
- **A saved correction or high-latitude rule is kept** when the screen saves.
- **The place can be removed.**
- **The times use the phone's time zone.** A place in another zone shows in the phone's clock.

## Still to do in plan 18

The corrections of up to 30 minutes, the high-latitude rule, the city list, GPS, the default method, the travel question, the Hijri adjustment and the 30-day cache.

## Interface text

The `prayer_*` keys in `strings.xml`, both languages. The wording is provisional; the owner writes the final one.
