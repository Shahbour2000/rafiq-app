# DELETION_LIST (canonical; manual deletion on GitHub; not part of any ZIP)

Originally verified against GitHub `main` at `8677d4fcbbd20347aed05804018cea3b2e696b13` (2026-12-16). Re-verified 2026-12-18 at `b5055561a8cc1616507e3351559415f1e5bf4331` (live clone): all 22 paths below are still tracked; no workflow or document depends on them (the only references are to the files themselves, history notes, or the probe project's own files). Replaces `docs/DELETION_LIST (1).md`, which refers to the older state 17d7647.

**Status 2026-12-19:** rows 1-22 landed on `main` through PR #3 from branch `phase0/deletions-rows-1-22` (merge commit `75c1e12a6ce567da3cb383e130f3ca1d2fb666e6`; 22 files deleted). Rows 23-28 in section C were removed from `main` through PR #4 from branch `cleanup/delete-rows-23-28` (merge commit `1c378821d70eb53385e083fd7f9d08db04eb517b`; 6 files deleted).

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

## B. Redundant or stale documents in `docs/` (present on `main`: copies of delivery side files; keep the checksum files outside the repository)
| # | Path | Reason |
| --- | --- | --- |
| 13 | `docs/COMPLETION_REPORT (1).md` | duplicate of the stale 2026-12-16 (b) report (says HEAD 4045407, API 34 unknown); the canonical report is `docs/COMPLETION_REPORT.md` |
| 14 | `docs/DELETION_LIST (1).md` | duplicate that refers to state 17d7647; canonical is `docs/DELETION_LIST.md` |
| 15 | `docs/Rafiq-phase0-update-2026-12-16.files.sha256` | checksum of an earlier ZIP that is not in the repository |
| 16 | `docs/Rafiq-phase0-update-2026-12-16.zip.sha256` | same |
| 17 | `docs/Rafiq-phase0-update-b-2026-12-16.files.sha256` | same |
| 18 | `docs/Rafiq-phase0-update-b-2026-12-16.zip.sha256` | same |
| 19 | `docs/COMPLETION_REPORT (2).md` | duplicate of an older report; canonical is `docs/COMPLETION_REPORT.md` |
| 20 | `docs/DELETION_LIST (2).md` | duplicate of an older list; canonical is `docs/DELETION_LIST.md` |
| 21 | `docs/Rafiq-phase0-update-c-2026-12-16.files.sha256` | checksum of an earlier ZIP that is not in the repository |
| 22 | `docs/Rafiq-phase0-update-c-2026-12-16.zip.sha256` | same |

Checksum files belong next to the ZIP, not in the repository. `docs/DELIVERY_MANIFEST_*.md` stay (historical evidence).

```powershell
git rm -r tools/toolchain-probe
git rm .github/workflows/toolchain-probe.yml
git rm "docs/COMPLETION_REPORT (1).md" "docs/DELETION_LIST (1).md"
git rm docs/Rafiq-phase0-update-2026-12-16.files.sha256 docs/Rafiq-phase0-update-2026-12-16.zip.sha256
git rm docs/Rafiq-phase0-update-b-2026-12-16.files.sha256 docs/Rafiq-phase0-update-b-2026-12-16.zip.sha256
git rm "docs/COMPLETION_REPORT (2).md" "docs/DELETION_LIST (2).md"
git rm docs/Rafiq-phase0-update-c-2026-12-16.files.sha256 docs/Rafiq-phase0-update-c-2026-12-16.zip.sha256
```
No workflow or document depends on any of these files.

## C. Found on 2026-12-18 (not among the 22; needs the owner's confirmation, same rule as section B)
Commit b505556 added two more delivery checksum files to `docs/`. They are the same category as rows 15-18 and 21-22 (checksums of a ZIP that is not in the repository). They are **not** part of the 22 and nothing was deleted by Claude.
| # | Path | Reason |
| --- | --- | --- |
| 23 | `docs/Rafiq-phase0-update-d-2026-12-16.files.sha256` | checksum of the Update D ZIP, not in the repository |
| 24 | `docs/Rafiq-phase0-update-d-2026-12-16.zip.sha256` | same |

```powershell
git rm docs/Rafiq-phase0-update-d-2026-12-16.files.sha256 docs/Rafiq-phase0-update-d-2026-12-16.zip.sha256
```
| 25 | `docs/Rafiq-phase0-verify-update-d-2026-12-18.patch` | the delivery patch of 2026-12-18 (e), committed by mistake; the content is already in the tree |
| 26 | `docs/SHA256SUMS (1).txt` | checksums of that delivery, committed by mistake |

Rows 25-26 appeared on `main` after delivery (e) (commit 29be072). Rule going forward: the patch and the checksum file are for checking the ZIP and are **not** repository content.
```powershell
git rm "docs/Rafiq-phase0-verify-update-d-2026-12-18.patch" "docs/SHA256SUMS (1).txt"
```
| 27 | `docs/DO-NOT-COMMIT-SHA256SUMS.txt` | checksums of delivery (f), committed by mistake in 28dc936 despite the file name |
| 28 | `docs/DO-NOT-COMMIT-ui-language-tests.patch` | the 815-line delivery patch of (f), committed by mistake in 28dc936 |

```powershell
git rm docs/DO-NOT-COMMIT-SHA256SUMS.txt docs/DO-NOT-COMMIT-ui-language-tests.patch
```
Going forward keep checksum files next to the ZIP, outside the repository. The delivery of 2026-12-19 (ز) ships no patch or checksum file inside its ZIP.
