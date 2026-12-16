# Request size limits (plan 15, R12)

Status: Phase 0 proposal, generated, checked in CI. No fixed "16 KB" figure exists anywhere.

The limit per analysis kind is the **schema worst case plus a 25 % margin, rounded up to 1 KiB**. The worst case is computed by `tools/derive_limits.py` from `schemas/digest.schema.json` and `schemas/answer.schema.json` (every array and string is bounded; an unbounded one makes the tool fail). `limits.json` is the generated result; `tools/check_contracts.py` fails when it is stale and also builds a maximal instance per kind, validates it against the schema and checks that its real size is within 95-100 % of the derived bound.

| Message | Worst case (bytes) | Limit stored in `ai_config` (bytes) |
|---|---|---|
| digest, onboarding (14 days) | 177 540 | 222 208 |
| digest, weekly (7 days) | 112 202 | 140 288 |
| digest, daily (1 day) | 56 198 | 70 656 |
| answer (any kind) | 80 928 | 101 376 |

These are ceilings for validation and abuse protection, not expected sizes. Real digests are far smaller (most arrays are short). Phase 6 measures real sizes with synthetic data and may tighten bounds in the schema; the numbers are then regenerated (`python3 tools/derive_limits.py . --write`), never edited by hand.

`ai_config` keys (backend, Phase 6): `max_request_bytes.digest.onboarding|weekly|daily`, `max_request_bytes.answer`.
