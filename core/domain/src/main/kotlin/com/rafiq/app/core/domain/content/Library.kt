package com.rafiq.app.core.domain.content

data class CollectionSummary(val key: String, val title: String)

data class ContextTag(val key: String, val name: String)

data class ContextFacet(val name: String, val tags: List<ContextTag>)

/** [min] equals [max] for a fixed count. */
data class Repeat(val min: Int, val max: Int)

/**
 * One text as a screen shows it. [relation] and [contextName] are set only in a list by context;
 * [repeat] only in a collection, and only when the text is said more than once.
 */
data class LibraryEntry(
    val unitKey: String,
    val arabic: String,
    val citation: String?,
    val translation: String?,
    val translationSource: String?,
    val relation: Relation? = null,
    val contextName: String? = null,
    val repeat: Repeat? = null,
)

/**
 * The Library by occasion and by context (plan 28, Phase 1). Every call reads content.db and blocks.
 *
 * `language` is the interface language: Arabic shows the Arabic original alone, and every other language reads
 * as English, which adds the translation under it (plan 5).
 */
class Library(private val store: ContentStore) {

    fun collections(language: String): List<CollectionSummary> {
        val sorts = store.collectionSorts()
        return store.collectionTitles(contentLanguage(language))
            .map { (key, title) -> CollectionSummary(key, title) }
            // Occasion order first; a collection without an occasion comes after those with one.
            .sortedWith(compareBy<CollectionSummary> { sorts[it.key] ?: Int.MAX_VALUE }.thenBy { it.title })
    }

    /** What the licences of the shipped texts ask the app to show (plan 9; 0014). Stored data, shown as written. */
    fun attributions(): List<String> = store.attributionTexts().filter { it.isNotBlank() }.distinct().sorted()

    /** The context tags that lead to at least one text, grouped by facet. */
    fun contexts(language: String): List<ContextFacet> {
        val content = contentLanguage(language)
        val tags = store.tags()
        val parents = parentsOf(tags)
        val used = HashSet<String>()
        for (link in store.links()) {
            var next: String? = link.tagKey
            while (next != null && used.add(next)) next = parents[next]
        }
        val tagNames = store.tagNames(content)
        val facetNames = store.facetNames(content)
        return tags.filter { it.key in used }
            .groupBy { it.facetKey }
            .mapNotNull { (facet, inFacet) ->
                val name = facetNames[facet] ?: return@mapNotNull null
                val named = inFacet.mapNotNull { tag -> tagNames[tag.key]?.let { ContextTag(tag.key, it) } }
                if (named.isEmpty()) null else ContextFacet(name, named.sortedBy { it.name })
            }
            .sortedBy { it.name }
    }

    fun collection(collectionKey: String, language: String): List<LibraryEntry> {
        val placements = store.placements(collectionKey).sortedBy { it.position }
        val texts = texts(placements.map { it.unitKey }, language)
        return placements.mapNotNull { texts.entry(it.unitKey)?.copy(repeat = repeatOf(it)) }
    }

    /** Everything that fits a context the user chose, prescribed first (plan 9; no screen limit, 0020). */
    fun context(tagKey: String, language: String): List<LibraryEntry> {
        val items = ContextRetrieval(store.links(), parentsOf(store.tags()), store.sameText())
            .retrieve(listOf(ActiveContext(tagKey, Certainty.DECLARED)), limit = Int.MAX_VALUE)
        val texts = texts(items.map { it.unitKey }, language)
        val names = store.tagNames(contentLanguage(language))
        return items.mapNotNull { item ->
            texts.entry(item.unitKey, item.referenceKey)
                ?.copy(relation = item.relation, contextName = names[item.tagKey])
        }
    }

    private fun texts(unitKeys: List<String>, language: String): Texts {
        val content = contentLanguage(language)
        // Arabic never touches translations (plan 9).
        val pieces = unitKeys.chunked(MAX_KEYS)
        val translations =
            if (content == ARABIC) emptyList() else pieces.flatMap { store.translations(it, content) }
        return Texts(
            arabic = pieces.fold(emptyMap<String, String>()) { all, piece -> all + store.arabicTexts(piece) },
            references = pieces.flatMap { store.references(it) }.sortedBy { it.key }.groupBy { it.unitKey },
            translations = translations.associateBy { it.unitKey },
            sourceNames = store.sourceNames(translations.map { it.sourceKey }.distinct()),
        )
    }

    private class Texts(
        val arabic: Map<String, String>,
        val references: Map<String, List<SourceReference>>,
        val translations: Map<String, Translated>,
        val sourceNames: Map<String, String>,
    ) {
        fun entry(unitKey: String, referenceKey: String? = null): LibraryEntry? {
            val own = references[unitKey].orEmpty()
            val translation = translations[unitKey]
            return LibraryEntry(
                unitKey = unitKey,
                arabic = arabic[unitKey] ?: return null,
                citation = (own.firstOrNull { it.key == referenceKey } ?: own.firstOrNull())?.citation,
                translation = translation?.text,
                translationSource = translation?.let { it.translator ?: sourceNames[it.sourceKey] },
            )
        }
    }

    private fun parentsOf(tags: List<TagInfo>): Map<String, String> =
        tags.mapNotNull { tag -> tag.parentKey?.let { tag.key to it } }.toMap()

    private fun repeatOf(placement: Placement): Repeat? {
        val min = placement.repeat ?: placement.repeatMin ?: return null
        val max = placement.repeat ?: placement.repeatMax ?: min
        return if (max > 1) Repeat(min, max) else null
    }

    private fun contentLanguage(language: String) = if (language == ARABIC) ARABIC else ENGLISH

    private companion object {
        const val ARABIC = "ar"
        const val ENGLISH = "en"

        /** Keys asked for at once: SQLite before Android 12L binds at most 999 values in a statement. */
        const val MAX_KEYS = 900
    }
}
