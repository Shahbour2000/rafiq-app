# 0031 - The prayer-time engine, on the Adhan library (vendored)

Status: proposed, 2026-12-29. Applies to plan section 18.

## The library, vendored

The source of `batoulapps/adhan-kotlin` 0.0.7 (tag `adhan2-v0.0.7`, commit `6a0426f`, MIT) is in `core/domain/src/main/kotlin/com/batoulapps/adhan2/`, with its `LICENSE` and `UPSTREAM.md`. It is not a dependency, so there is nothing new for `gradle/verification-metadata.xml`.

**Why not the published artifact.** In `deps-verification` runs on branch `adhan-calculator`, `adhan2` 0.0.7 and then 0.0.6 failed on the project's Java 17 with `UnsupportedClassVersionError` (the owner's side's report; the logs were not read here). The owner's order (2026-12-29): an older release first, then vendoring; the JDK and toolchain are not raised.

**One change to the source.** `kotlinx-datetime` and `kotlin.time.Instant` are replaced by `java.time` in five files. The first report named that library's published files too as needing a newer Java. Plan 18's "no external dependencies" now holds.

**How it is known to be 0.0.7.** `UPSTREAM.md` lists each file's git blob id, upstream and here; 15 of 20 are the same, and `tools/tests/test_vendored_adhan.py` holds every file to its record. The unmodified 0.0.7 and the vendored copy, both compiled here, gave identical results (sunrise included) for 1,084,062 cases: 2024-2027, latitudes from 80 south to 69.65 north, longitudes right round and beside the 180th meridian, every method, convention, night rule, rounding and twilight. 84,535 of those throw (no sunrise or sunset), alike in both.

**Keeping it.** A fix upstream does not arrive by itself. To take one, copy the files again, redo the date-type change and update `UPSTREAM.md`.

MIT asks for its notice to go with copies. The licence is beside the source; the app has no open-source notices yet, and they belong on the About screen (0028).

## Three corrections to release 0.0.7

Upstream `main` has fixes that no release has. These three are made in `AdhanPrayerCalculator`, each with a test that failed without it:

1. **Dubai's Asr** is one minute after the angle, not three. With 0.0.7, 135 of the 150 days of the 2026 timetable are two minutes or more out. The library's own `main` makes the same change.
2. **The default rule for high latitudes** goes by distance from the equator. 0.0.7 applies it north of it only. Same change on `main`.
3. **Beside the date line** (Apia, for one) 0.0.7 gives the next day's times; the calculator asks again for the right day.

It also gives no times at all where the library throws (no sunset) or returns times out of order. Every day has its five up to 65.5 degrees north and south; at 66 some June days have none. What the app says then is a design question.

0.0.7 already has the fix for the 180th meridian, which 0.0.6 lacks; a test covers it. When a newer version is copied in, remove corrections 1 and 2 if the tests pass without them.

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

## One comparison is enough

Decided by the owner, 2026-12-30: the reference tables above are the test, as they are. The second cross-check of plan 18 (a second implementation over 365 days) is not done.

## Left for later

- The 30-day cache in `user.db` (a new table and migration, not approved), the "custom" method, the default method by country and the travel question (it needs a distance the plan does not give).
- Settings and display (0028).
