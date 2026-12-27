package com.rafiq.app.core.domain.content

/** Where one text sits in a collection: order and counts belong to the placement, not to the text. */
data class Placement(val unitKey: String, val position: Int, val repeat: Int?, val repeatMin: Int?, val repeatMax: Int?)

data class SourceReference(val key: String, val unitKey: String, val citation: String)

data class Translated(val unitKey: String, val text: String, val translator: String?, val sourceKey: String)

data class TagInfo(val key: String, val facetKey: String, val parentKey: String?)

/**
 * Read access to content.db (plan 9). Every call blocks, so callers keep it off the main thread. It holds
 * reviewed rows only. [language] is the content language, "ar" or "en".
 */
interface ContentStore {
    fun collectionTitles(language: String): Map<String, String>

    /** The lowest occasion sort of each collection that has an occasion. */
    fun collectionSorts(): Map<String, Int>

    fun placements(collectionKey: String): List<Placement>

    fun arabicTexts(unitKeys: List<String>): Map<String, String>

    fun references(unitKeys: List<String>): List<SourceReference>

    /** The preferred translation of each unit that has one. */
    fun translations(unitKeys: List<String>, language: String): List<Translated>

    fun sourceNames(sourceKeys: List<String>): Map<String, String>

    /** The attribution line of every licence in the file that asks for one. */
    fun attributionTexts(): List<String>

    fun links(): List<TagLink>

    /** Pairs related by variant_of or excerpt_of. */
    fun sameText(): List<Pair<String, String>>

    fun tags(): List<TagInfo>

    fun tagNames(language: String): Map<String, String>

    fun facetNames(language: String): Map<String, String>
}
