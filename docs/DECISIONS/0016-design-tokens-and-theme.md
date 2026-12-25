# 0016: One tokens file, a theme above it, no literals in screens

Status: decided by the owner on 2026-12-24.

## Decision

- `core/designsystem/.../Tokens.kt` holds every colour, every font size with its line height and weight, the
  spacing scale, the shape and the two faces (Amiri, Source Serif 4; `0010`).
- `RafiqTheme` (`Theme.kt`) is the only way in: `RafiqTheme.colors`, `.typography`, `.spacing`, `.shapes`,
  `.specimen`. Raw tokens are `internal`.
- A screen writes no literal colour, font size or dp. A missing value is added to the tokens file.
- `tools/check_design_tokens.py` enforces this in CI; its header lists what it catches and what it cannot see.

## Notes

- No value changed. Three values that screens already rendered through Material defaults are now written in the
  tokens file: the counter's size and weight, and the divider colour.
- Material roles the app does not use keep Material's defaults. Using one means naming it in the tokens first.
- Android resource XML cannot import Kotlin, so the launcher icon repeats two colours; the check keeps them
  equal to the tokens.
