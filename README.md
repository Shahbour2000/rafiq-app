# Rafiq (رفيق)

Arabic-first, offline-first Android companion for adhkar and duas: reminders, a smart tasbeeh, contextual modes, audio and optional AI-assisted personalization. Native Kotlin and Jetpack Compose. Zero-budget: free tools only.

**Status: Phase 0 (foundation).** No product features yet. The governing document is `Rafiq - Project Plan v0.3.10.md` (frozen). Decisions are in `docs/DECISIONS/` (precedence 0005 > 0004 > 0003 > 0002 > 0001 > plan). Phase 0 progress: `docs/PHASE0_PROGRESS.md`.

## Layout
| Path | Holds |
| --- | --- |
| `app/` | Android app shell: theme, runtime language switch, font specimen |
| `core/domain/` | Pure Kotlin (no Android) |
| `core/data/` | Android library for storage and clients (empty in Phase 0) |
| `core/designsystem/` | Design tokens and theme (the only place for colors, fonts, spacing, shapes) |
| `shared/contracts/` | Schemas, fixtures and contract documents (no code) |
| `tools/` | Python check scripts and their tests (not a Gradle module) |
| `docs/` | Project documents, decisions, execution guide |
| `.github/workflows/ci.yml` | Build, tests and checks; no signing, no secrets |

## Toolchain (verified by CI, `docs/DECISIONS/0005` R18)
JDK 17, Gradle 9.9.4, AGP 9.4.1 (built-in Kotlin), Kotlin 2.5.0, Compose BOM 2026.12.00, compileSdk 37.1, minSdk 26. Versions live only in `gradle/libs.versions.toml`.

## Checks without Android (Python 3, PyYAML)
```
python3 -m unittest discover -s tools/tests
python3 tools/check_strings.py .
python3 tools/check_modules.py .
python3 tools/check_manifest.py .
python3 tools/check_network.py .
python3 tools/check_workflows.py .
python3 tools/check_contrast.py .
```

## Security
No keystore, password, token or API key is ever committed (`.gitignore`, `docs/EXECUTION_GUIDE.md` section 9). Releases are signed on the owner's computer.
