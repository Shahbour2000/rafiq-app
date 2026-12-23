package com.rafiq.app.core.domain

private const val WESTERN_ZERO = '0'
private const val ARABIC_INDIC_ZERO = '\u0660' // ٠

/**
 * Rewrites the digits of [text] for the app language (docs/DECISIONS/0010): Arabic-Indic for Arabic,
 * Western for every other language. Only digits change; separators and signs stay as they are.
 *
 * [languageTag] is the language the app is showing, passed in by the caller. The platform default locale
 * is deliberately not read: it can differ from the app language chosen inside the app.
 */
fun localizeDigits(text: String, languageTag: String): String {
    val arabic = LanguageChoice.fromTags(languageTag) == LanguageChoice.ARABIC
    val from = if (arabic) WESTERN_ZERO else ARABIC_INDIC_ZERO
    val to = if (arabic) ARABIC_INDIC_ZERO else WESTERN_ZERO
    return buildString(text.length) {
        for (char in text) {
            append(if (char in from..(from + 9)) to + (char - from) else char)
        }
    }
}
