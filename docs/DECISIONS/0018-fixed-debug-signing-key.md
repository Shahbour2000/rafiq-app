# 0018: One fixed debug signing key, committed to the repository

Status: decided by the owner on 2026-12-26. Implemented the same day.

## The problem it solves

Until now every CI run signed the debug APK with the debug keystore Gradle creates fresh on the runner. A new
APK therefore carried a different signature from the one already installed, and Android refused to install it
over the old one ("App not installed" / package conflict). The only workaround was uninstalling the app, which
deletes `user.db` (the count and the settings) because there is no backup yet (plan Phase 4).

## Decision

- One debug key is committed at `ci/debug.keystore` (PKCS#12, alias `rafiq-debug`, password `rafiq-debug`,
  valid to 2054). `app/build.gradle.kts` signs the `debug` build type with it, so **every** debug build, on the
  owner's machine or in CI, carries the same signature and a new APK installs over the previous one.
- **It is a debug key and it is public.** The repository is public (`0004`), so the key is readable by anyone.
  That is accepted: it signs nothing that is distributed, and an Android debug key is not a trust anchor. What
  it does not do: it is never used for a release. `release` sets no `signingConfig`, so a release build stays
  unsigned until the real key exists (plan Phase 4; the owner's Phase 0 item 9, the signing-key backup).
- This is why the key is committed rather than kept in GitHub Actions secrets: `tools/check_workflows.py`
  already fails any workflow that references `secrets.` (decision `0005` R6, "no secrets in CI"), and a
  committed key needs no manual setup on any machine and no secret to be re-entered when the repository moves.

## What it does not fix

- **One uninstall is still required, once.** The build installed on the owner's phone today was signed with a
  key that was generated inside a CI runner and then discarded, so nothing can match it. After that uninstall,
  every later APK updates in place.
- A release build is still unsigned, and no release has been made. The real signing key, its backup and the
  GitHub Release are Phase 4 work.

## Checks

- `ci/debug.keystore` exists and is tracked (`.gitignore` keeps `*.keystore` out except this one path).
- The certificate the APK is signed with equals the keystore's certificate
  (`SHA256 D6:76:33:F6:80:71:01:D9:3D:DA:8D:CD:C9:D4:1F:7F:A3:BC:17:F7:DB:FA:0B:CF:5C:C3:A2:E2:CC:A2:28:D2`).
  Verified on the CI artifact of the first build after this change: the certificate DER sits verbatim in the
  APK Signing Block, at offset 15465216 of the 15,512,797-byte file.
- **Two builds, one signature.** Run `51955230004` (`adcda53`) and run `51956610230` (`cf19a2f`, an empty commit
  over the same tree) produced byte-identical artifacts: both `app-debug.apk` at 15,512,797 bytes, both
  `sha256 ab9a5505599ea0f9...`, both carrying the certificate above. Nothing depends on the runner any more.
- `release` has no `signingConfig` in `app/build.gradle.kts`.
