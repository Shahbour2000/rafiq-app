package com.rafiq.app.core.domain.content

import com.rafiq.app.core.domain.content.Relation.GENERAL
import com.rafiq.app.core.domain.content.Relation.PRESCRIBED
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** The Library's rules over a store in memory. Every text here is synthetic. */
class LibraryTest {
    private val store = FakeStore()
    private val library = Library(store)

    @Test
    fun collectionsComeInOccasionOrderWithATitleInTheLanguage() {
        assertEquals(listOf("early", "late", "loose"), library.collections("en").map { it.key })
        assertEquals("مبكرة", library.collections("ar").first().title)
    }

    @Test
    fun aCollectionWithoutATitleInTheLanguageIsNotShown() {
        assertEquals(listOf("early"), library.collections("ar").map { it.key })
    }

    @Test
    fun aCollectionKeepsItsOrderAndCounts() {
        val entries = library.collection("early", "en")
        assertEquals(listOf("b", "a", "c"), entries.map { it.unitKey })
        assertEquals(listOf(Repeat(3, 3), null, Repeat(3, 7)), entries.map { it.repeat })
    }

    @Test
    fun arabicShowsTheOriginalAndItsSourceAndNeverAsksForTranslations() {
        val entry = library.collection("early", "ar").first()
        assertEquals("text b", entry.arabic)
        assertEquals("citation b1", entry.citation)
        assertNull(entry.translation)
        assertNull(entry.translationSource)
        assertEquals(0, store.translationQueries)
    }

    @Test
    fun englishAddsTheTranslationAndItsOwnSource() {
        val (b, a, c) = library.collection("early", "en")
        assertEquals("english b" to "Translator B", b.translation to b.translationSource)
        assertEquals("english a" to "Source name", a.translation to a.translationSource)
        // No translation: the Arabic is still there.
        assertEquals("text c" to null, c.arabic to c.translation)
    }

    @Test
    fun anyOtherInterfaceLanguageReadsAsEnglish() {
        assertEquals("english b", library.collection("early", "fr").first().translation)
    }

    @Test
    fun contextsListOnlyTagsThatLeadSomewhere() {
        val facets = library.contexts("en")
        assertEquals(listOf("Facet"), facets.map { it.name })
        // "parent" has no row of its own on unit a, but includes its child; "unused" has none at all.
        assertEquals(listOf("Child", "Parent"), facets.single().tags.map { it.name })
    }

    @Test
    fun aContextGroupsPrescribedFirstAndNamesItsBasis() {
        val entries = library.context("parent", "en")
        assertEquals(listOf(PRESCRIBED, GENERAL), entries.map { it.relation })
        assertEquals(listOf("Child", "Parent"), entries.map { it.contextName })
        // The prescribed line cites the reference that says so, not the unit's first one.
        assertEquals("citation a2", entries.first().citation)
    }

    @Test
    fun aCollectionCarriesNoContextLabel() {
        assertNull(library.collection("early", "en").first().relation)
    }

    @Test
    fun browsingByContextShowsEveryMatch() {
        val many = (1..12).map { "m$it" }
        assertEquals(14, Library(FakeStore(many)).context("parent", "en").size)
    }

    @Test
    fun aLongListIsReadInPiecesOldAndroidCanBind() {
        val many = (1..2000).map { "m$it" }
        val store = FakeStore(many)
        assertEquals(2002, Library(store).context("parent", "en").size)
        // SQLite before Android 12L takes at most 999 bound values in one statement.
        assertEquals(900, store.largestRequest)
    }

    @Test
    fun attributionsAreListedOnceAndInAStableOrder() {
        assertEquals(listOf("Alpha", "Beta"), Library(FakeStore()).attributions())
    }

    private class FakeStore(private val extra: List<String> = emptyList()) : ContentStore {
        var translationQueries = 0
        var largestRequest = 0

        private fun note(keys: List<String>) {
            largestRequest = maxOf(largestRequest, keys.size)
        }

        override fun collectionTitles(language: String) =
            if (language == "ar") mapOf("early" to "مبكرة")
            else mapOf("loose" to "Loose", "late" to "Late", "early" to "Early")

        override fun collectionSorts() = mapOf("late" to 20, "early" to 10)

        override fun placements(collectionKey: String) = listOf(
            Placement("c", 30, null, 3, 7),
            Placement("b", 10, 3, null, null),
            Placement("a", 20, 1, null, null),
        )

        override fun arabicTexts(unitKeys: List<String>): Map<String, String> {
            note(unitKeys)
            return unitKeys.associateWith { "text $it" }
        }

        override fun references(unitKeys: List<String>): List<SourceReference> {
            note(unitKeys)
            return listOf(
                SourceReference("a_2", "a", "citation a2"),
                SourceReference("a_1", "a", "citation a1"),
                SourceReference("b_1", "b", "citation b1"),
            ).filter { it.unitKey in unitKeys }
        }

        override fun translations(unitKeys: List<String>, language: String): List<Translated> {
            translationQueries++
            note(unitKeys)
            return listOf(
                Translated("a", "english a", null, "source"),
                Translated("b", "english b", "Translator B", "source"),
            ).filter { it.unitKey in unitKeys }
        }

        override fun sourceNames(sourceKeys: List<String>) = mapOf("source" to "Source name")

        override fun links() = listOf(
            TagLink("b", "parent", GENERAL, null),
            TagLink("a", "child", PRESCRIBED, "a_2"),
        ) + extra.map { TagLink(it, "parent", GENERAL, null) }

        override fun attributionTexts() = listOf("Beta", " ", "Alpha", "Beta")

        override fun sameText() = emptyList<Pair<String, String>>()

        override fun tags() = listOf(
            TagInfo("parent", "facet", null),
            TagInfo("child", "facet", "parent"),
            TagInfo("unused", "facet", null),
        )

        override fun tagNames(language: String) =
            mapOf("parent" to "Parent", "child" to "Child", "unused" to "Unused")

        override fun facetNames(language: String) = mapOf("facet" to "Facet")
    }
}
