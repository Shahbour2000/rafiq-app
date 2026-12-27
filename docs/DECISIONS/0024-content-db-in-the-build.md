# 0024 - content.db is built by the Android build

Status: **proposed**, 2026-12-28. Waiting for the owner. Applies to plan section 9, "How content gets into the app".

The plan says a build tool generates `content.db` and the APK ships it as a prebuilt asset. It does not say who runs the tool. As a patch: a Gradle task per variant in `app/build.gradle.kts` runs `tools/build_content.py` on `content/` and adds the result to the assets. The database is never committed.

- **New build requirement:** building the app now needs Python 3 and `jsonschema` (4.26.0, the version CI pins) on the machine. Reason: the tool that validates the content needs it, and running it inside the build means an APK cannot carry content that was not validated. It is not packaged into the app. `-Prafiq.python=<path>` names the interpreter.
- **No text, no file:** while no text is reviewed, the APK carries no `content.db` and the app shows no Library, as before.
- **Other way:** build the file by hand and commit it. Not chosen: a binary in the repository can differ from the content files that were reviewed.
