package com.rafiq.app.core.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class LanguageChoiceTest {
    @Test
    fun emptyTagsMeanSystem() {
        assertEquals(LanguageChoice.SYSTEM, LanguageChoice.fromTags(""))
    }

    @Test
    fun arabicTagsMapToArabic() {
        assertEquals(LanguageChoice.ARABIC, LanguageChoice.fromTags("ar"))
        assertEquals(LanguageChoice.ARABIC, LanguageChoice.fromTags("ar-EG"))
        assertEquals(LanguageChoice.ARABIC, LanguageChoice.fromTags("ar_SA,en"))
    }

    @Test
    fun englishTagsMapToEnglish() {
        assertEquals(LanguageChoice.ENGLISH, LanguageChoice.fromTags("en"))
        assertEquals(LanguageChoice.ENGLISH, LanguageChoice.fromTags("en-US"))
    }

    @Test
    fun unsupportedLanguageFallsBackToSystem() {
        assertEquals(LanguageChoice.SYSTEM, LanguageChoice.fromTags("fr"))
    }

    @Test
    fun tagsRoundTrip() {
        for (choice in LanguageChoice.values()) {
            assertEquals(choice, LanguageChoice.fromTags(choice.tag))
        }
    }
}
