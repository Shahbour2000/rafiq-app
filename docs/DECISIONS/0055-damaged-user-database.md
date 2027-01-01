# 0055 - A damaged user.db is copied before Android deletes it

Status: proposed, 2027-01-01. Applies to plan section 22 (user data safety) and `docs/DATABASE.md`; code in `core/domain/.../userdata/DamagedDatabase.kt` and `core/data/.../userdata/DatabaseCheck.kt`.

## The problem

Android's default answer to a database it finds corrupt is to delete the file. A damaged `user.db` therefore took everything the user had recorded with it, and nothing said so. The copy taken before a migration did not help: it is removed once the migration is done.

## Readings

- **Checked at each opening** with `PRAGMA quick_check`, off the main thread, before Room touches the file.
- **A copy, never a move or a delete.** What happens to the original stays with Android and Room: an unreadable file is replaced by an empty one and the app starts again.
- **Two copies at most.** The first, `user.db.damaged`, is never written over; later damage goes to `user.db.damaged-latest`.
- **A damaged file leaves the pre-migration copy alone.**
- **Nothing is shown.** The recovery screen of plan 22 needs a design. The copy stays in the app's private folder; there is no way yet to read it back or take it off the phone.

## Not covered

Restoring from the copy. Damage that SQLite first meets while the app is running: the copy is taken at the next opening only if the file is still there. Uninstalling or clearing the app's data removes the copies too.
