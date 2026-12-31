# 0025 - Starting Phase 2, and readings of the schedule engine

Status: the phase order decided by the owner, the readings proposed, 2026-12-28. Applies to plan sections 19 and 28.

## Phase 2 before Phase 1 is accepted

Plan 28 says a new major phase does not start until the previous deliverable is reviewed and approved.

**Decided by the owner, relayed 2026-12-28:** continue. Each plan is worked to full completion and the work does not pause. What is late in Phase 1 is the owner's own texts, not the engineering work; they are added as soon as he sends them.

His rule for any other item that stops on him: skip it, build the next one, and keep the blocked one on a list (`docs/STATUS.md`, "Waiting on the owner").

## Readings of section 19 in `core/domain/.../schedule`

- A fixed time the clock skips (daylight saving) is due at the first minute after the gap (changed to plan 19, 0047); one the clock repeats is due once, the first time.
- A prayer-anchored schedule's repeat days are the prayer's days, even when the offset passes midnight.
- An offset is less than a day either way.
- A date with no known prayer time (no location yet) has no occurrence. Nothing is said about it.
- "Next" means strictly later than the given instant.

Mode anchors and mode conditions wait for modes (Phase 3). Limits, quiet hours, merging and snooze are the next items of Phase 2.
