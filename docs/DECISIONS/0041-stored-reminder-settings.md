# 0041 - Stored place, quiet hours and cadence level


Status: proposed, 2026-12-31. The migration itself was approved by the owner on 2026-12-31. Applies to plan sections 8, 18, 19 and 13.2; code in `core/domain/.../ReminderSettingsStore.kt` and `core/data/.../RoomReminderSettingsStore.kt`.

## Readings

- **`user.db` version 4** adds `prayer_settings`, `quiet_hours` and `cadence`, one row each, class B. Older tables are not touched.
- **The place** is coordinates with the method, Asr convention, high-latitude rule and corrections, since it is not usable without them. It stays in `user.db`; Android backup is off.
- **Plan 8 names** `prayer_day` (30 cached days) too: not added, the times are computed when needed.
- **Nothing set means as before:** no prayer times, no quiet hours, the first cadence level.
- **The cadence rule (0013, 0027) is not run yet.** The scheduler only reads the stored level. Running it changes how often Rafiq speaks, so it is its own item.

## Interface text

None: no screen in this item.
