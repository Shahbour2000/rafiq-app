# 0031 - The prayer-time engine, and the Adhan library check

Status: proposed, 2026-12-29. Applies to plan section 18.

## The maintenance check the plan asks for

`batoulapps/adhan-kotlin`, read on 2026-12-29:

- Maintained: the last commit on `main` is 2026-12-20. MIT.
- The release on Maven Central is `com.batoulapps.adhan:adhan2:0.0.7` (the artefact page gives its age as 6 months). `main` has changes that are not released.
- The plan says it has no external dependencies. That is not so for this version: it brings `org.jetbrains.kotlinx:kotlinx-datetime:0.8.0`.

Proposed: use it. Writing the astronomy ourselves is the plan's fallback and is not needed.

## What is written, without the library

`core/domain` `prayer/`: the settings, the user's corrections (30 minutes at most), and `PrayerTimetable`, which gives schedules their anchors over a `PrayerCalculator`. No calculator exists yet, so the app computes no times.

## Left for later

- The calculator over the library. It adds a dependency, so `gradle/verification-metadata.xml` needs the `deps-verification` workflow.
- The reference tests of section 18. The library's `Shared/Times` files are its own test data, some with a tolerance of 2 minutes; they are not taken as the published timetables the plan asks for.
- The 30-day cache in `user.db` (a new table and migration, not approved), the "custom" method, the default method by country and the travel question (it needs a distance the plan does not give).
