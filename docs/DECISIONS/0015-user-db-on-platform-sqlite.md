# 0015: user.db on the platform SQLite - rejected

Status: **rejected by the owner, 2026-12-25.** user.db is Room, as the approved plan says (sections 6 and 8).

## What was proposed

Build the first user.db tables on the platform SQLite instead of Room. The patch that carried the proposal was never merged.

## Decision

- user.db is Room, from its first version, while the database is still empty.
- The store is behind `TasbeehStore` in `core/domain`; nothing above `core/data` sees Room.
- `UserSchema` stays the registry of tables and retention classes (plan 13.2); an instrumented test compares it with what Room creates.
- Dependency verification stays strict. Checksums for Room and KSP are written by the `deps-verification` workflow from what Gradle downloads.

## Versions

Room 2.8.5 and KSP 2.3.13, proposed by Claude and accepted by the owner on 2026-12-25.
