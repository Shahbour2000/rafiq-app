package com.rafiq.app.core.domain

/**
 * The three language states of the app (plan section 5, 0005 R11): follow the system, Arabic, English.
 * [tag] is the BCP 47 tag handed to the platform; the empty string means "follow the system".
 */
enum class LanguageChoice(val tag: String) {
    SYSTEM(""),
    ARABIC("ar"),
    ENGLISH("en");

    companion object {
        /** Maps the language tags of the current application locales to a choice. Unknown tags count as SYSTEM. */
        fun fromTags(tags: String): LanguageChoice {
            val primary = tags.trim().substringBefore(',').substringBefore('-').substringBefore('_').lowercase()
            return when (primary) {
                "ar" -> ARABIC
                "en" -> ENGLISH
                else -> SYSTEM
            }
        }
    }
}
