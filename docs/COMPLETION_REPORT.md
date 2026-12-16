# Completion report (canonical, updated 2026-12-16 c)

Replaces the stale copies (`docs/COMPLETION_REPORT (1).md` is redundant and listed for manual deletion). Phase 0 is **NOT complete**.

## History (do not rewrite)
| Stage | Base commit | Result |
| --- | --- | --- |
| Stage 2 | ba53511 -> 17d7647 | CI run 49647333950 FAIL (Gradle plugin resolution; cause never observed, `DECISIONS/0008`) |
| Update (a) | 4045407 | run 49781269153: checks PASS, build/unit PASS, API 26 PASS, API 34 FAIL (assertion not visible) |
| Update (b) | 0c085b2 | run 49786279677: same results; API 34 output showed the system locale stayed `ar` after requesting `en` (`DECISIONS/0009`) |
| Update (c), this delivery | **0c085b22fb18f85d9fe5004b0521bb2f4a6d56f2** | not yet run in CI |

## Current state
- **API 34 root cause:** probable (test issued the switch with no live activity; AppCompat silently ignores it on API 33+), **not verified**. Race and `en`/`en-US` hypotheses: not supported (0009).
- **Fix:** instrumented test rewritten to switch from a live activity, assert Arabic, English, a fresh activity and the round trip, with full per-step diagnostics. **Written, not compiled, not run.**
- Python tests 50 OK and the six repository checks 0 problems (run locally); everything else needs CI.
- Verdict: **LOCALE FIX NOT VERIFIED** until a run is green on API 26 and API 34.

## Open for the owner
Delete the files in `docs/DELETION_LIST.md`; mockup approval (A-0.3); signing backup (T-0.3); device baselines (A-0.1); manual check on the Honor X7b (S5); run `fonts-fetch` and `deps-verification` from the Actions tab.
