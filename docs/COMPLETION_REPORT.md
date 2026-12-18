# Completion report (canonical, updated 2026-12-16 c)

Replaces the stale copies (`docs/COMPLETION_REPORT (1).md` is redundant and listed for manual deletion). Phase 0 is **NOT complete**.

## History (do not rewrite)
| Stage | Base commit | Result |
| --- | --- | --- |
| Stage 2 | ba53511 -> 17d7647 | CI run 49647333950 FAIL (Gradle plugin resolution; cause never observed, `DECISIONS/0008`) |
| Update (a) | 4045407 | run 49781269153: checks PASS, build/unit PASS, API 26 PASS, API 34 FAIL (assertion not visible) |
| Update (b) | 0c085b2 | run 49786279677: same results; API 34 output showed the system locale stayed `ar` after requesting `en` (`DECISIONS/0009`) |
| Update (c) | 0c085b2 -> 8677d4f | run 49790499545: locale switching WORKS on API 26 and 34 (ar -> en -> fresh en); both jobs FAIL on `Cannot run onActivity since Activity has been destroyed already` (test lifecycle defect) |
| Update (d), this delivery | **8677d4fcbbd20347aed05804018cea3b2e696b13** | not yet run in CI |

## Current state
- **Original API 34 failure:** explained and resolved in Update C evidence (switch issued with no live activity). No product change was needed; `en`/`en-US` is not a problem.
- **Update C failure (both targets):** destroyed-activity access in the test after launching/closing a second `ActivityScenario`.
- **Update D fix:** lifecycle-registry based test (main-thread RESUMED lookup, immutable snapshots, one scenario + `recreate()`, identity proof of the fresh instance, round trip back to Arabic, safe cleanup). **Written, not compiled, not run.**
- Python tests 50 OK and the six repository checks 0 problems (run locally); everything Android needs CI.
- Verdict: **ACTIVITY LIFECYCLE FIX NOT VERIFIED** until a run is green on API 26 and API 34.

## Open for the owner
Delete the files in `docs/DELETION_LIST.md`; mockup approval (A-0.3); signing backup (T-0.3); device baselines (A-0.1); manual check on the Honor X7b (S5); run `fonts-fetch` and `deps-verification` from the Actions tab.
