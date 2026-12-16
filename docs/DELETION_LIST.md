# DELETION_LIST (canonical; manual deletion on GitHub; not part of any ZIP)

Verified against GitHub `main` at `0c085b22fb18f85d9fe5004b0521bb2f4a6d56f2` (listing via API on 2026-12-16). Replaces `docs/DELETION_LIST (1).md`, which refers to the older state 17d7647.

## A. Temporary toolchain probe (12 paths, still present)
| # | Path | Reason |
| --- | --- | --- |
| 1 | `.github/workflows/toolchain-probe.yml` | probe finished (run 49520140476); still runs on push |
| 2 | `tools/toolchain-probe/README.md` | probe project |
| 3 | `tools/toolchain-probe/settings.gradle.kts` | probe project |
| 4 | `tools/toolchain-probe/build.gradle.kts` | probe project |
| 5 | `tools/toolchain-probe/gradle.properties` | probe project |
| 6 | `tools/toolchain-probe/app/build.gradle.kts` | probe project |
| 7 | `tools/toolchain-probe/app/src/main/AndroidManifest.xml` | probe project |
| 8 | `tools/toolchain-probe/app/src/main/res/resources.properties` | probe project |
| 9 | `tools/toolchain-probe/app/src/main/res/values/strings.xml` | probe project |
| 10 | `tools/toolchain-probe/app/src/main/res/values-ar/strings.xml` | probe project |
| 11 | `tools/toolchain-probe/app/src/main/java/probe/toolchain/ProbeActivity.kt` | probe project |
| 12 | `tools/toolchain-probe/app/src/test/java/probe/toolchain/ProbeTest.kt` | probe project |

## B. Redundant or stale documents in `docs/` (present on `main`, created by copying delivery side files into the repository)
| # | Path | Reason |
| --- | --- | --- |
| 13 | `docs/COMPLETION_REPORT (1).md` | duplicate of the stale 2026-12-16 (b) report (says HEAD 4045407, API 34 unknown); the canonical report is `docs/COMPLETION_REPORT.md` |
| 14 | `docs/DELETION_LIST (1).md` | duplicate that refers to state 17d7647; canonical is `docs/DELETION_LIST.md` |
| 15 | `docs/Rafiq-phase0-update-2026-12-16.files.sha256` | checksum of an earlier ZIP that is not in the repository |
| 16 | `docs/Rafiq-phase0-update-2026-12-16.zip.sha256` | same |
| 17 | `docs/Rafiq-phase0-update-b-2026-12-16.files.sha256` | same |
| 18 | `docs/Rafiq-phase0-update-b-2026-12-16.zip.sha256` | same |

Checksum files belong next to the ZIP, not in the repository. `docs/DELIVERY_MANIFEST_*.md` stay (historical evidence).

```powershell
git rm -r tools/toolchain-probe
git rm .github/workflows/toolchain-probe.yml
git rm "docs/COMPLETION_REPORT (1).md" "docs/DELETION_LIST (1).md"
git rm docs/Rafiq-phase0-update-2026-12-16.files.sha256 docs/Rafiq-phase0-update-2026-12-16.zip.sha256
git rm docs/Rafiq-phase0-update-b-2026-12-16.files.sha256 docs/Rafiq-phase0-update-b-2026-12-16.zip.sha256
```
No workflow or document depends on any of these files.
