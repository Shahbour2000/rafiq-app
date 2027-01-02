# 0062: the prayer times kept ahead

Date: 2027-01-02. Item 5 of `docs/CLAUDE_FIX_LIST_2027-01-01.md`; plan 18.

## Decision

- New table `prayer_times` in `user.db` (version 6, class W): one row a day, the five times in epoch milliseconds, the user's corrections included. A prayer that cannot be given is null.
- The 30 days from today are kept, and the 4 days before them, which a wake reads back over.
- Each row names what it was computed from: the time zone, the place, the method, Asr, the high-latitude rule and the corrections. Rows that name anything else are not read.
- The days are written at the first question, and again when one of the 30 is missing (so on the first question of a new day). Every wake asks when a place is stored, which covers the app start and a changed time zone or clock.
- Saving or removing the place deletes the rows. They are deleted outright, not marked: they come from the place.
- A day outside the kept ones is computed once per question and not stored.
- The calculation is unchanged.

## Not covered

- An update of the calculation or of the zone rules shows at the next day's rewrite.
- Removing the place still only marks the `prayer_settings` row (plan 8, 0041), so the coordinates stay in that row until the next save.
