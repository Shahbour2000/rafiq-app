# R8 keep rules for release builds.
#
# Phase 0 has no reflection, no serialization and no JNI, so the rules that ship inside Compose, AndroidX and
# Kotlin are enough and this file is empty on purpose. Add a rule only together with a comment saying what
# breaks without it, and keep that comment next to the rule.
