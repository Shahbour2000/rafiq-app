# 0022 - A text ships only with its English translation

Status: proposed 2026-12-27; **kept by the owner**, 2026-12-30 (0034). Applies to plan section 9, "Sourcing and verification workflow", step 7, and `tools/build_content.py`.

The plan says the build tool checks that every shipped item has an English translation with its own source and a cleared licence. Decision 0014 says what is not reviewed yet is left out without failing the build. Read together:

- a reviewed text with **no** English translation in the content files stops the build;
- a reviewed text whose translation exists and is **not reviewed yet** is left out, like an unreviewed text.

Consequence: a Quran verse cannot ship until a source for its English translation is named (0014 section 5).
