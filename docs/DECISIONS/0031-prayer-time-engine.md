# 0031 - The prayer-time engine, on the Adhan library

Status: proposed, 2026-12-29. Applies to plan section 18.

## The library

`com.batoulapps.adhan:adhan2:0.0.6` (`batoulapps/adhan-kotlin`, MIT), in `core/domain`. Read on 2026-12-29: the last commit on `main` is 2026-12-20.

**It brings `org.jetbrains.kotlinx:kotlinx-datetime:0.7.1` with it.** Plan 18 describes the library as having no external dependencies; that is not so. Accepted as part of using it: `AdhanPrayerCalculator` does not use it directly.

**Why not 0.0.7, the latest.** The `deps-verification` run on the branch failed with `UnsupportedClassVersionError`: the published 0.0.7 needs a newer Java than the project's 17. The owner's order (2026-12-29): an older release if one passes the reference tests; otherwise vendor the source with its licence; do not raise the JDK. 0.0.6 passes them with the same results. Its published file has not yet been loaded by CI; if it fails the same way, the source is vendored.

**What 0.0.6 gets wrong.** It lacks 0.0.7's fix for places beside the 180th meridian. A few days a year come out with no times, or for the day before: four in 2026 at Taveuni, Fiji (pinned by a test); Funafuti, Suva, Anadyr, Adak and the Chathams are affected too. Apia, Tonga, Wallis, Auckland, Tarawa and Kiritimati showed none over 2026-2030. A comparison of 0.0.6 and 0.0.7 over 2026, on a grid of 7.5 degrees of longitude and ten latitudes, differed only at 180 itself.

MIT asks for its notice to go with copies. The app has no open-source notices yet; they belong on the About screen (0028).

## Three corrections to the released library

`main` has fixes that no release has. These three are made in `AdhanPrayerCalculator`, each with a test that failed without it:

1. **Dubai's Asr** is one minute after the angle, not three. With the release, 135 of the 150 days of the 2026 timetable are two minutes or more out. The library's own `main` makes the same change.
2. **The default rule for high latitudes** goes by distance from the equator. The release applies it north of it only. Same change on `main`.
3. **Beside the date line** (Apia, for one) the release gives the next day's times; the calculator asks again for the right day.

It also gives no times at all where the library throws (no sunset) or returns times out of order. Every day has its five up to 65.5 degrees north and south; at 66 some June days have none. What the app says then is a design question.

When a newer release arrives, remove corrections 1 and 2 if the tests pass without them.

## Against published timetables

Plan 18 asks for at least three cities, each with at least two methods, within one minute. Seven cities are tested (`core/domain/src/test/resources/prayer-reference/`), 588 days, DST changes and London's latitude included.

| Table | Result |
| --- | --- |
| Dubai, Makkah, Doha, London | every time within a minute |
| Singapore | one Asr, 2020-03-09, two minutes |
| Ankara (a newspaper) | four Isha, two minutes |
| Kuwait City (a phone app) | one Fajr, two minutes |

Proposed departures from the plan:

- **One method per city.** An official timetable is computed one way, so a second method for the same city has nothing published to be compared with.
- **The differences above are accepted**, written into the tests one by one.
- The tables are the library authors' transcriptions; the publishers' pages were not read.

Muslim World League, Egyptian, Karachi and North America have no reference here, and Kuwait and Turkey only an app's and a newspaper's: the first four are only checked for giving five times in order.

## Left for later

- The cross-check of plan 18 against a second, independent implementation over 365 days.
- The 30-day cache in `user.db` (a new table and migration, not approved), the "custom" method, the default method by country and the travel question (it needs a distance the plan does not give).
- Settings and display (0028).
