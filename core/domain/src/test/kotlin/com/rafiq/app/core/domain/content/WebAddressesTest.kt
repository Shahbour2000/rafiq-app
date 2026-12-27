package com.rafiq.app.core.domain.content

import org.junit.Assert.assertEquals
import org.junit.Test

class WebAddressesTest {

    private fun found(line: String) = webAddresses(line).map { line.substring(it) }

    @Test
    fun anAddressInBracketsStopsBeforeTheBracket() {
        assertEquals(listOf("https://example.invalid"), found("Text: Project (https://example.invalid), 2026"))
    }

    @Test
    fun punctuationAfterAnAddressIsNotPartOfIt() {
        assertEquals(listOf("https://example.invalid/a.html"), found("See https://example.invalid/a.html."))
    }

    @Test
    fun aLineWithoutAnAddressHasNone() {
        assertEquals(emptyList<String>(), found("sunnah.com"))
    }
}
