# DELETION_LIST — manual deletion on GitHub (not part of the ZIP)

Verified against GitHub `main` at `17d764730d3b053e570426925b6660b3ec4474a2` (the top-level entries via the API; the subtree matches the probe project as delivered earlier).
All 12 paths are **temporary** (toolchain probe, evidence already recorded in `docs/DECISIONS/0005` R18 and `docs/PRE_IMPLEMENTATION_FINAL_CLOSURE.md` section 12). Status: **still present on GitHub, deletion pending (manual).**

| # | Path | Reason | Temporary / obsolete | Doc / workflow impact |
|---|---|---|---|---|
| 1 | `.github/workflows/toolchain-probe.yml` | Probe finished (run 49520140476); it still runs on push | temporary | none: `ci.yml` does not reference it; `tools/check_workflows.py` only scans existing workflows |
| 2 | `tools/toolchain-probe/README.md` | probe project | temporary | none |
| 3 | `tools/toolchain-probe/settings.gradle.kts` | probe project | temporary | none |
| 4 | `tools/toolchain-probe/build.gradle.kts` | probe project | temporary | none |
| 5 | `tools/toolchain-probe/gradle.properties` | probe project | temporary | none |
| 6 | `tools/toolchain-probe/app/build.gradle.kts` | probe project | temporary | none |
| 7 | `tools/toolchain-probe/app/src/main/AndroidManifest.xml` | probe project | temporary | none |
| 8 | `tools/toolchain-probe/app/src/main/res/resources.properties` | probe project | temporary | none |
| 9 | `tools/toolchain-probe/app/src/main/res/values/strings.xml` | probe project | temporary | none |
| 10 | `tools/toolchain-probe/app/src/main/res/values-ar/strings.xml` | probe project | temporary | none |
| 11 | `tools/toolchain-probe/app/src/main/java/probe/toolchain/ProbeActivity.kt` | probe project | temporary | none |
| 12 | `tools/toolchain-probe/app/src/test/java/probe/toolchain/ProbeTest.kt` | probe project | temporary | none |

Command (PowerShell, in the repo root, on a clean `main`):
```powershell
git rm -r tools/toolchain-probe
git rm .github/workflows/toolchain-probe.yml
```
Documents mentioning the probe (`docs/CHANGES.md`, `docs/PRE_IMPLEMENTATION_FINAL_CLOSURE.md`, `docs/DECISIONS/0005`) are historical evidence and now say the deletion is pending; they do not depend on these files existing.
