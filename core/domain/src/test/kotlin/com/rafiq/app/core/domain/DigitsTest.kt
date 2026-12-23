package com.rafiq.app.core.domain

import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

class DigitsTest {

    private val western = "0123456789"
    private val arabicIndic = "\u0660\u0661\u0662\u0663\u0664\u0665\u0666\u0667\u0668\u0669"

    @Test
    fun arabicShowsArabicIndicDigits() {
        assertEquals(arabicIndic, localizeDigits(western, "ar"))
        assertEquals(arabicIndic, localizeDigits(western, "ar-EG"))
        assertEquals(arabicIndic, localizeDigits(arabicIndic, "ar"))
    }

    @Test
    fun englishShowsWesternDigits() {
        assertEquals(western, localizeDigits(arabicIndic, "en"))
        assertEquals(western, localizeDigits(arabicIndic, "en-GB"))
        assertEquals(western, localizeDigits(western, "en"))
    }

    @Test
    fun onlyDigitsChange() {
        assertEquals("v \u0661.\u0660 (Android \u0668)", localizeDigits("v 1.0 (Android 8)", "ar"))
        assertEquals("v 1.0 (Android 8)", localizeDigits("v \u0661.\u0660 (Android \u0668)", "en"))
    }

    @Test
    fun platformDefaultLocaleHasNoEffect() {
        val previous = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag("ar-EG"))
            assertEquals(western, localizeDigits(western, "en"))
            Locale.setDefault(Locale.ENGLISH)
            assertEquals(arabicIndic, localizeDigits(western, "ar"))
        } finally {
            Locale.setDefault(previous)
        }
    }
}
