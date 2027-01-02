# The release build, and the key it is signed with

Short version: releases are signed with the owner's own key, built by the `release` workflow, and handed out as an
APK on the run page. The key is not in this repository. Decision: `docs/DECISIONS/0059`.

## Getting a signed build

1. GitHub > Actions > **release** > **Run workflow** > branch `main` > Run.
2. When it finishes (about 4 minutes), open the run and download the artifact **rafiq-release-apk**.
3. The run fails on purpose if the APK is not signed by the expected certificate, so a green run is a signed APK.

A tag that starts with `v` starts the same workflow, for when releases are tagged.

## The first install on the phone

The debug APK and the release APK are signed by different keys, so Android will not install one over the other.
Once, and only once:

1. **Uninstall the current Rafiq** on the phone: Settings > Apps > Rafiq > Uninstall. This deletes the tasbeeh
   count, the reminder settings and the notification log. Nothing else is lost.
2. Download the release APK on the phone from the run page, or copy it over.
3. Open the APK. If the phone asks, allow the browser or file manager to install unknown apps.
4. Install, open Rafiq, and check the counter, the reminders screen and the library.
5. From here on every later release APK installs over this one: no uninstall again.

If the install is refused, the phone still has the debug build (same package name, different key), or the file came
from the `ci` workflow's `rafiq-debug-apk` artifact instead of the `release` one.

## The key

- PKCS12, alias `rafiq-release`, valid until 2056. Its certificate SHA-256 is written into
  `.github/workflows/release.yml` as `EXPECTED_CERT_SHA256`; change the key and that line changes with it.
- Kept in three places: the four GitHub repository secrets, the owner's vault, and the owner's own copy.
- If it is lost from all three, no update can install over the app that is on the phone: the next build would be a
  new app, installed after an uninstall. That is the whole reason for the copies.

## For the developer

- `app/build.gradle.kts` creates the `rafiqRelease` signing config only when `RAFIQ_RELEASE_STORE_FILE` is set.
  Without it, `assembleRelease` produces an unsigned APK, which is what a checkout on a machine should produce.
- Do not add the key to the repository, to a branch, to a test, or to a log line. `tools/check_secrets.py` scans
  the tree and the APK; `tools/check_workflows.py` allows repository secrets in `release.yml` and nowhere else.
- The debug key in `ci/debug.keystore` (decision 0018) is unchanged and stays for local builds and the instrumented
  tests. It is not a distribution key.
