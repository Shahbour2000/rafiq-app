# 0020 - Library screen: how the gaps in the plan are read

Status: **proposed**, 2026-12-27. Waiting for the owner. Applies to plan sections 9 and 28 (Phase 1, "Library by occasion and context").

## Read this way in the code (the plan does not say)

1. **A new copy per install.** The app copies the bundled `content.db` to `content-<install time>.db` and deletes older copies. `docs/SPIKE_ROOM_PREBUILT_DB.md` suggests naming it by content version or hash; the install time needs nothing read from the file first, at the cost of one copy after an update that did not change the content.
2. **No content, no button.** An APK without `content.db` (every build today) does not show the Library.
3. **Citations are shown as stored.** `citation_text` has one form, not one per language, and its digits are not localized.
4. **A count is shown only when it is more than one.**
5. **A collection or tag without a name in the interface language is left out**, as is a tag that leads to no text.
6. **A list by context is capped at five**, the screen limit of plan 9.

## For the owner

Point 6: plan 9 gives five for "a screen". Read for suggestions it is right; for someone browsing the Library by context it hides the rest. Options: (a) keep five, (b) show everything that matches when the user is browsing. Recommendation: (b). The code does (a) until you decide.

## Not decided here

Licences that require attribution need a place to show it before such content ships. Today an entry shows its citation and the translator or source name only.
