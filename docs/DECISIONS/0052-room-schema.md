# 0052 - The exported Room schema

Status: proposed, 2027-01-01. Applies to plan section 25 (Room migration tests) and `docs/DATABASE.md`; code in `tools/check_room_schema.py` and `.github/workflows/ci.yml`.

## The problem

The schema of `user.db` must be committed and was not: only a Gradle build writes it.

## Readings

- **CI writes it and hands it out** as the artifact `room-schema`. The build cache does not keep the file, so `core:data` is built again for it.
- **A committed version never changes.** If the build writes it differently, the run fails: the change needs a new version and a migration.
- **A version not committed yet is a warning,** not a failure, so a patch with a new migration can pass before its schema file exists.
- **A build that writes nothing fails.**

## How it gets into the repository

From a green run, download `room-schema` and unpack it into `core/data/schemas/` without editing, then commit. The same after each new version.

## Not covered

Only the version being built can be compared; the shapes of versions 1 to 4 were never exported. `content.db` exports none.
