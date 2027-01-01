# 0051 - What the string check covers

Status: proposed, 2027-01-01. Applies to plan section 25 (no hard-coded strings, six Arabic plural forms) and extends 0005 R10; code in `tools/check_strings.py`.

## Added

- **XML and the manifest** of the UI modules: `label`, `text`, `hint`, `title`, `description`, `summary` and `contentDescription` with words instead of a resource. `tools:` attributes are design-time only and pass.
- **Plural forms:** all six in Arabic, `one` and `other` in the default English, `other` in any further language.
- **Format values:** a translation of a string takes the same values as the default, in any order.

## Readings

- **A plural form may leave the number out**, as Arabic does for one and two, but may not take a value no default form takes.
- **A lone `%` is not a value**, nor is `%%`: "50% done" passes.
- **Strings marked `formatted="false"`** are not compared.

## Not covered

The Kotlin limits named in the tool (a literal held in a variable in a file without a `@Composable`), and the items of a `string-array`.

## Effect today

The repository passes. It has no plurals yet; the rule meets the first one.
