# 0053 - The network and permission rules checked by CI

Status: proposed, 2027-01-01. Applies to plan section 15 (network security, logging); code in `tools/check_network.py`, `tools/check_manifest.py` and `.github/workflows/ci.yml`.

## The problem

Section 15 asks for a check of every URL the app can call and for no crash reporting SDK; nothing enforced either. The permission allowlist read only the app's own manifest, so a library could add a permission to the APK unseen.

## Readings

- **No host is allowed yet.** The app calls nothing. The backend and GitHub hosts go into `ALLOWED_HOSTS` with the feature that first needs them. A cleartext address is refused whatever the host.
- **An address means one written in a string or a resource** of a non-test source set. Comments and XML namespaces are not addresses. A stored content attribution is data, not code, and is not read.
- **Libraries are refused by name** (crash reporting, analytics, advertising) in the version catalog and the build files.
- **The built APK is held to the same permission allowlist** (`aapt2 dump permissions`), plus the one permission androidx.core declares under the app's own name. A dump that names no package fails.

## Not covered

An address assembled from parts, a library that arrives only through another one and asks for no permission, and the test that a cleartext request fails (the app makes no request yet).
