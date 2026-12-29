# Vendored: Adhan (Kotlin)

- Source: https://github.com/batoulapps/adhan-kotlin, directory `adhan/src/commonMain/kotlin/com/batoulapps/adhan2`
- Version: 0.0.7, tag `adhan2-v0.0.7`, commit `6a0426fcd764785df70428abd21db0fae2db234c`
- Copied: 2026-12-29
- Licence: MIT, Copyright (c) 2016 Batoul Apps (`LICENSE`, copied from the same commit)
- Why it is here and not a dependency: `docs/DECISIONS/0031`

## Left out

`Qibla.kt`, `SunnahTimes.kt` and `internal/QiblaUtil.kt`: nothing uses them.

## Changed

One change only: `kotlinx-datetime` and `kotlin.time.Instant` are replaced by `java.time`, in the five files marked below (imports, type and unit names, the calls that build and convert dates). No calculation is changed. The app's corrections are not made here; they are in `AdhanPrayerCalculator`.

## Files

The ids are git blob ids (`git hash-object <file>`); the first can be checked against the upstream tree (`git ls-tree -r adhan2-v0.0.7`). `tools/tests/test_vendored_adhan.py` checks the second.

| File | Upstream id | Id here | |
| --- | --- | --- | --- |
| `CalculationMethod.kt` | `5a5fbd0b2b78c973025079e931c7929b14b87418` | `5a5fbd0b2b78c973025079e931c7929b14b87418` | unchanged |
| `CalculationParameters.kt` | `e023c431f89775591d6fbe3de6cd050ade21cc27` | `e023c431f89775591d6fbe3de6cd050ade21cc27` | unchanged |
| `Coordinates.kt` | `66c9eac956aeff54cc7dd7e7c128b59614ca44ef` | `66c9eac956aeff54cc7dd7e7c128b59614ca44ef` | unchanged |
| `HighLatitudeRule.kt` | `d91f4bc572053e1e817341043845ebf33ff812ad` | `d91f4bc572053e1e817341043845ebf33ff812ad` | unchanged |
| `Madhab.kt` | `3a30ccc9c31b43d80a3ea57478dcddd712ee4606` | `3a30ccc9c31b43d80a3ea57478dcddd712ee4606` | unchanged |
| `Prayer.kt` | `81d671ad40c6c88a6e70b58281570d69d1a06bbb` | `81d671ad40c6c88a6e70b58281570d69d1a06bbb` | unchanged |
| `PrayerAdjustments.kt` | `bac9174bdbcd3225033853bacb8ad5eac98c5988` | `bac9174bdbcd3225033853bacb8ad5eac98c5988` | unchanged |
| `PrayerTimes.kt` | `2b54a930ec8dc80c7b0f051c459a387289a68bb0` | `06bbf7e45bd208854074e28c5bdd9cc40a260ad6` | changed |
| `data/CalendarUtil.kt` | `5d8dd550828bd2e284bda87deb4d4ab5765cb315` | `95d5df0df44d8fb4b8f71aedde8237bf57c09f53` | changed |
| `data/DateComponents.kt` | `bcfa8786b47e577c6634760a8f9cb046616331c1` | `ee7650123b27bcb457d5d0a4c39d5d5ac01baef0` | changed |
| `data/TimeComponents.kt` | `03dace7f8ce4320925801130090fae867a8a6c13` | `012103ab3b4874f6a5308297d42bac74a4c0e810` | changed |
| `internal/Astronomical.kt` | `c67fa1e752137cc05c213c9a77eb073e146a63da` | `c67fa1e752137cc05c213c9a77eb073e146a63da` | unchanged |
| `internal/CalendricalHelper.kt` | `be9749d7677abdd17bd4c605e9200a24dff5caee` | `ca3c6e85b5d8ca08169594955e80728aa31fbfed` | changed |
| `internal/DoubleExtensions.kt` | `76258591c5cdbf551924aea4e37e5feb8ae69576` | `76258591c5cdbf551924aea4e37e5feb8ae69576` | unchanged |
| `internal/DoubleUtil.kt` | `162fedce97826aae93198bec24419d0828e93662` | `162fedce97826aae93198bec24419d0828e93662` | unchanged |
| `internal/ShadowLength.kt` | `78145655a4a5d9cd87b436654732ef42708206d5` | `78145655a4a5d9cd87b436654732ef42708206d5` | unchanged |
| `internal/SolarCoordinates.kt` | `d2603f62e46601716f7f8d4b2c815254d819898b` | `d2603f62e46601716f7f8d4b2c815254d819898b` | unchanged |
| `internal/SolarTime.kt` | `ca24f23a3fa5e28ed83d5debc2a5e89ed08a999e` | `ca24f23a3fa5e28ed83d5debc2a5e89ed08a999e` | unchanged |
| `model/Rounding.kt` | `ca7472d6d8947ec8e0310c998d7cc633233b0c74` | `ca7472d6d8947ec8e0310c998d7cc633233b0c74` | unchanged |
| `model/Shafaq.kt` | `82155c5046a49604f313d884a84043f364c51f8b` | `82155c5046a49604f313d884a84043f364c51f8b` | unchanged |
