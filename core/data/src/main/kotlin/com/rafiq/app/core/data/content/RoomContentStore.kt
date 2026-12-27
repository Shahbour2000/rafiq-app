package com.rafiq.app.core.data.content

import android.content.Context
import androidx.room.Room
import com.rafiq.app.core.domain.content.ContentStore
import com.rafiq.app.core.domain.content.Placement
import com.rafiq.app.core.domain.content.Relation
import com.rafiq.app.core.domain.content.SourceReference
import com.rafiq.app.core.domain.content.TagInfo
import com.rafiq.app.core.domain.content.TagLink
import com.rafiq.app.core.domain.content.Translated
import java.io.InputStream
import java.util.concurrent.Callable

private const val BUNDLED_ASSET = "content.db"
private const val FILE_PREFIX = "content-"
private const val FILE_SUFFIX = ".db"

/** The store over the content.db this APK carries, or null when it carries none (no reviewed content yet). */
fun openBundledContent(context: Context): ContentStore? {
    val app = context.applicationContext
    if (BUNDLED_ASSET !in app.assets.list("").orEmpty()) return null
    // A new install or update gets a new file name, so its content is copied instead of the old copy being kept
    // (docs/SPIKE_ROOM_PREBUILT_DB.md). Older copies are deleted here.
    val installed = app.packageManager.getPackageInfo(app.packageName, 0).lastUpdateTime
    val name = "$FILE_PREFIX$installed$FILE_SUFFIX"
    app.databaseList()
        .filter { it.startsWith(FILE_PREFIX) && it.endsWith(FILE_SUFFIX) && it != name }
        .forEach { app.deleteDatabase(it) }
    return openContentStore(app, name) { app.assets.open(BUNDLED_ASSET) }
}

/** Nothing is copied or opened until the first read, which therefore must not be on the main thread. */
fun openContentStore(context: Context, fileName: String, source: () -> InputStream): ContentStore =
    RoomContentStore(
        Room.databaseBuilder(context.applicationContext, ContentDatabase::class.java, fileName)
            .createFromInputStream(Callable { source() })
            .build(),
    )

private class RoomContentStore(database: ContentDatabase) : ContentStore {
    private val dao = database.contentDao()

    override fun collectionTitles(language: String): Map<String, String> =
        dao.collectionTitles(language).associate { it.collectionKey to it.title }

    override fun collectionSorts(): Map<String, Int> {
        val sorts = dao.occasions().associate { it.key to it.sort }
        return dao.collectionOccasions()
            .groupBy { it.collectionKey }
            .mapNotNull { (collection, links) ->
                links.mapNotNull { sorts[it.occasionKey] }.minOrNull()?.let { collection to it }
            }
            .toMap()
    }

    override fun placements(collectionKey: String): List<Placement> =
        dao.items(collectionKey).map { Placement(it.unitKey, it.position, it.repeatCount, it.repeatMin, it.repeatMax) }

    override fun arabicTexts(unitKeys: List<String>): Map<String, String> =
        dao.units(unitKeys).associate { it.key to it.arabicText }

    override fun references(unitKeys: List<String>): List<SourceReference> =
        dao.references(unitKeys).map { SourceReference(it.key, it.unitKey, it.citationText) }

    override fun translations(unitKeys: List<String>, language: String): List<Translated> =
        dao.translations(unitKeys, language)
            // One per unit: "en" sorts before a regional "en-GB".
            .distinctBy { it.unitKey }
            .map { Translated(it.unitKey, it.text, it.translator, it.sourceKey) }

    override fun sourceNames(sourceKeys: List<String>): Map<String, String> =
        dao.sources(sourceKeys).associate { it.key to it.name }

    override fun attributionTexts(): List<String> = dao.attributedLicences().mapNotNull { it.attributionText }

    override fun links(): List<TagLink> =
        dao.unitContexts().map {
            val relation = if (it.relation == "prescribed") Relation.PRESCRIBED else Relation.GENERAL
            TagLink(it.unitKey, it.tagKey, relation, it.referenceKey)
        }

    override fun sameText(): List<Pair<String, String>> = dao.sameText().map { it.fromUnitKey to it.toUnitKey }

    override fun tags(): List<TagInfo> = dao.tags().map { TagInfo(it.key, it.facetKey, it.parentKey) }

    override fun tagNames(language: String): Map<String, String> =
        dao.tagNames(language).associate { it.tagKey to it.name }

    override fun facetNames(language: String): Map<String, String> =
        dao.facetNames(language).associate { it.facetKey to it.name }
}
