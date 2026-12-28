# 0025 - Starting Phase 2, and readings of the schedule engine

Status: proposed, 2026-12-28. Applies to plan sections 19 and 28.

## Phase 2 before Phase 1 is accepted

Plan 28 says a new major phase does not start until the previous deliverable is reviewed and approved. Phase 1's starter dataset still waits on the owner's texts. Phase 2 was started on the instruction relayed on 2026-12-28.

Proposed: Phase 2 code that needs no content proceeds; Phase 1 stays open and is accepted when the dataset is in.

## Readings of section 19 in `core/domain/.../schedule`

- A fixed time the clock skips (daylight saving) is due that much later; one the clock repeats is due once, the first time.
- A prayer-anchored schedule's repeat days are the prayer's days, even when the offset passes midnight.
- An offset is less than a day either way.
- A date with no known prayer time (no location yet) has no occurrence. Nothing is said about it.
- "Next" means strictly later than the given instant.

Mode anchors and mode conditions wait for modes (Phase 3). Limits, quiet hours, merging and snooze are the next items of Phase 2.
