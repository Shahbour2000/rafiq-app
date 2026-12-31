# 0038 - The check that there is no adhan in the build

Status: proposed, 2026-12-31. Applies to plan section 18, acceptance test 5; code in `tools/check_no_adhan.py`, run by CI.

It reads every source set of every module except the tests, and the build files.

## Readings

- **Audio resource:** any file with an audio extension, and any code or dependency that plays sound. The vibration and haptics of the counter are not sound.
- **Prayer-notification code:** notification or alarm classes in a package named `prayer`. Reminders anchored to a prayer are dhikr reminders and live with the schedules (plan 18).
- **Source, not the APK.** A dependency that brought its own audio would not be seen.

Plan 18 forbids adhan audio, not adhkar audio. When Phase 3 adds playback for adhkar (plan 28), this check is narrowed in the same change.
