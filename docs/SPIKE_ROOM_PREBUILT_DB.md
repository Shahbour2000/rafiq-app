# Spike: Room's prebuilt database when the version increases

**Method: reading Room's source. Nothing was run.** No Room dependency was added, so `gradle/verification-metadata.xml` is unchanged.

Source read, from `github.com/androidx/androidx`:
- Room 2.x: commit `63d01935f917832529598f50875f4961505be8e0` (version 2.8.0-rc01): `support/PrePackagedCopyOpenHelper.android.kt`, `RoomConnectionManager.kt`, `util/MigrationUtil.kt`.
- Room 3: commit `a5b1d70827bf9033b973b42e4114b68e82d1396e` (3.2.0-alpha01): `prepackage/PrePackagedCopySQLiteDriver.android.kt` only.

## When the asset is copied

On first open, Room 2.x:

1. No database file of that name: copies the asset.
2. File exists and its `user_version` equals `@Database(version)`: keeps it. **The asset is not looked at.**
3. Versions differ and a migration path exists: keeps the file and migrates.
4. Versions differ, no path, and a migration is required (the default): keeps the file, then fails with `A migration from X to Y was required but not found`.
5. Versions differ, no path, and destructive migration is allowed (`fallbackToDestructiveMigration...`): deletes the file and copies the asset.

## What this means for Rafiq

- **New content alone is never picked up.** `createFromAsset` compares layout versions, not content. An app update with a corrected text and the same `@Database(version)` keeps showing the old text. This includes a withdrawal.
- **Raising the version works only with destructive fallback.** Without it the app fails at open.
- **The asset's `user_version` must equal `@Database(version)`.** By the same source, a lower asset version with destructive fallback is copied, then all its tables are dropped and recreated empty.

## Recommendation

Keep `user_version` as the layout version (what the tool does) and let the app decide when to replace: give each content slot its own database file name, taken from the content version or hash, and open it with `createFromAsset` or `createFromFile`. A new name has no file, so case 1 applies every time. This matches the slots of plan 22.12. The app deletes old slot files itself.

## Not proven

- Any behaviour on a device or emulator.
- That Room accepts this database for real entities. No entities exist. Room validates a prebuilt database's columns, keys and indices against them, and the FTS4 options must match too.
- The released Room version the app will use; 2.8.0-rc01 is the last 2.x snapshot read here.
- Room 3 beyond the copy step. In its copy step, `deleted || dbFile.delete()` stops calling `delete()` after the first success, which by reading would leave `-wal` and `-journal` files beside a re-copied database. Check this if Room 3 is chosen.

To close these, the first app item that adds Room should carry an instrumented test: install version A, open, replace with version B, open, assert B's rows.
