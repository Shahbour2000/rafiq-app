# Completion report (canonical, updated 2026-12-18)

Replaces the stale copies (`docs/COMPLETION_REPORT (1).md` is redundant and listed for manual deletion). Phase 0 is **NOT complete**.

## History (do not rewrite)
| Stage | Base commit | Result |
| --- | --- | --- |
| Stage 2 | ba53511 -> 17d7647 | CI run 49647333950 FAIL (Gradle plugin resolution; cause never observed, `DECISIONS/0008`) |
| Update (a) | 4045407 | run 49781269153: checks PASS, build/unit PASS, API 26 PASS, API 34 FAIL (assertion not visible) |
| Update (b) | 0c085b2 | run 49786279677: same results; API 34 output showed the system locale stayed `ar` after requesting `en` (`DECISIONS/0009`) |
| Update (c) | 0c085b2 -> 8677d4f | run 49790499545: locale switching WORKS on API 26 and 34 (ar -> en -> fresh en); both jobs FAIL on `Cannot run onActivity since Activity has been destroyed already` (test lifecycle defect) |
| Update (d) | 8677d4f -> **b5055561a8cc1616507e3351559415f1e5bf4331** | run [50296528089](https://github.com/Shahbour2000/rafiq-app/actions/runs/50296528089): all four jobs PASS; the language test executed (1 executed, 0 failed, 0 skipped) on Android 8.0.0 and Android 14 emulators |
| 2026-12-18 verification delivery (this one) | b505556 | documentation only; no code changed; no new CI run yet |

## Current state (2026-12-18, base b505556 = live HEAD, snapshot verified byte-identical)
- **CI:** run 50296528089 green on all four jobs (read from the job logs). T-0.1 met by that run; one run only, no stability history.
- **Original API 34 failure and Update C failure:** both explained and closed (`DECISIONS/0009` sections b, d, e). Production code was never the cause.
- **Automated A-0.2:** verified on API 26 and API 34 emulators (ar -> en -> recreated activity in en -> ar, RTL/LTR, app label, AppCompat and system locale). Independent audit of the test and `LanguageSwitcher`: no verified defect; gaps G1-G6 recorded in 0009 (UI wiring untested, persistence untested, Android 8 persistence path needs the emulator, no flakiness estimate).
- Local checks re-run this session: Python tests 50 OK; six repository checks 0 problems; pattern secret scan clean. Gradle/emulator results are read from CI, not run here.
- Verdict: **A-0.2 NOT MET (manual S1-S7 pending on Honor X7b and on Android 8). Phase 0 is NOT complete.**

## Update 2026-12-18 evening (base 07bde59)
- `main` moved after delivery (e): PR #1 (review fixes: system bars, state hoisting, lint, release build type) and PR #2 (Gradle 9.9.4). Run [50327002822](https://github.com/Shahbour2000/rafiq-app/actions/runs/50327002822): five jobs green, including API 35 and lint. Job states read; test logs of this run not read.
- Written, **not compiled and not run**: `LanguageSelectionUiTest` (taps the real options), `LanguagePersistenceInstrumentedTest` (two phases with `force-stop`, run by `tools/ci_emulator_test.sh`), dependency `ui-test-junit4` (BOM-managed). CI is their first compile.
- Still **NOT MET**: A-0.2 (manual matrix), A-0.3, T-0.3, A-0.1. Phase 0 is NOT complete.

## Update 2026-12-19 (base 28dc936)
- Run [50383112683](https://github.com/Shahbour2000/rafiq-app/actions/runs/50383112683) on 28dc936 **failed to start**: committed merge-conflict markers in `ci.yml` (lines 204-207). Zero jobs, zero logs, so the new language tests have still never been compiled or run. Not a test or dependency failure.
- Fixed in delivery (ز): `ci.yml` resolved; `tools/check_workflows.py` now names conflict markers and unparseable YAML instead of crashing (3 new unit tests, 53 total pass). CI on the fix has not run yet.
- Earlier transient: run [50322589554](https://github.com/Shahbour2000/rafiq-app/actions/runs/50322589554) attempt 1, API 34 only, HTTP 429 from Maven Central; classified external (same commit passed in its push run).
- Phase 0 remains NOT complete.

## Open for the owner
Follow `docs/PHASE0_OWNER_ACTIONS.md`. Delete the paths in `docs/DELETION_LIST.md` (22, plus 2 proposed in section C); mockup approval (A-0.3); signing backup (T-0.3); device baselines (A-0.1); manual check on the Honor X7b (S5); run `fonts-fetch` and `deps-verification` from the Actions tab.

## Update 2026-12-19 (CI on the fix; base 4343dbf)
- `main` = `4343dbf`, whose tree equals the previously delivered fix (no difference to local commit `0d31257`). Run [50484078343](https://github.com/Shahbour2000/rafiq-app/actions/runs/50484078343): all five jobs green. API 26/34/35 each executed 2 instrumented tests, 0 failed, 0 skipped (`LanguageSwitchInstrumentedTest`, `LanguageSelectionUiTest`); persistence phase 1 and phase 2 PASS on all three (read from job logs).
- Evidence limits: one run per SHA; emulators, not physical devices; compile warning that `createAndroidComposeRule` is deprecated (v2 exists), not acted on.
- Still **NOT MET**: A-0.2 manual matrix (Honor X7b), A-0.3, T-0.3, A-0.1; pending owner actions: `fonts-fetch`, `deps-verification`, manual deletions (`docs/DELETION_LIST.md` rows 1-28 are all still present on main). Phase 0 is NOT complete.
