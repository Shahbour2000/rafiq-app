# 0058 - A network security configuration

Status: proposed, 2027-01-01. Applies to plan section 15 (network security); code in `app/src/main/res/xml/network_security_config.xml` and `tools/check_manifest.py`. Closes the cleartext gap of 0053.

## The problem

The plan asks for cleartext traffic to be disabled in the network security configuration, with a test that cleartext requests fail. There was only the manifest attribute, and no test on a device.

## Readings

- **No cleartext to any host, and only the system's certificates.** Both are Android's defaults for this app; writing them down means a change has to pass the check.
- **`usesCleartextTraffic="false"` stays** in the manifest.
- **The device test asks Android's policy.** Without the network permission a real request fails whatever the policy says.
- **No certificate pinning,** as the plan says: a rotation would lock out installed apps.

## Not covered

A configuration a library might add to the built APK under another name: the manifest can name only one.
