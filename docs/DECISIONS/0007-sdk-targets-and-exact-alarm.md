# 0007 - SDK targets (MN-11) and exact-alarm permission (B22)

Status: recorded in Phase 0 (plan 28 item 8: "MN-11, B22 recorded before Phase 2"). Priority: below 0005 and 0006.

## MN-11 - compileSdk / targetSdk
Confirmed facts:
- compileSdk **37.1** is required by the verified dependency set (Compose UI 1.13.1, Material3 1.5.0, Core 1.19.0 need 37/37.1) and was built successfully in toolchain probe run 2 (job-level success; see 0005 R17/R18 for the limits of that evidence).
- Google Play (page read 2026-12-15): from 31 Aug 2026 new apps and updates must target API 36; no later deadline was announced on that page; the page says nothing about apps distributed outside Play.

Decision:
- compileSdk 37.1, minSdk 26, **targetSdk 36**.
- Distribution is GitHub Releases, so Play policy informs the choice but does not bind it. Raising targetSdk to 37 is a separate, tested change (behaviour changes must be reviewed first) and is not part of Phase 0.
- Revisit before any Play listing and when Google announces a new target deadline.

## B22 - exact alarms
**Replaced by 0069** (2027-01-02): `SCHEDULE_EXACT_ALARM`, not Option A.

Plan section on B22 recommends **Option A: `USE_EXACT_ALARM` for the GitHub build**, with the existing banner/fallback to inexact reminders when exact alarms are unavailable (P1/P2).

Decision:
- Option A for the GitHub build. The permission is **not added in Phase 0**: `tools/check_manifest.py` forbids permissions until the phase that needs them (Phase 2), where it is added together with its explanation and the fallback.
- [Unverified] Whether Rafiq qualifies for `USE_EXACT_ALARM` on Google Play (restricted to alarm/calendar-core apps) is not established. Before any Play listing this must be re-decided, with `SCHEDULE_EXACT_ALARM` plus user grant as the fallback option.
- Reminders must keep working (late, not silent) when exact alarms are denied.
