package com.rafiq.app.core.data.content

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index

// The tables of content.db that the app reads. tools/build_content.py creates them, and Room refuses the file
// if a column, key or index differs; tools/tests/test_content_reader.py compares the two without a device.
// Tables the app does not read yet are not declared, and Room leaves them alone.

@Entity(tableName = "licence", primaryKeys = ["key"])
data class LicenceRow(
    val key: String,
    val name: String,
    @ColumnInfo(name = "permission_status") val permissionStatus: String,
    @ColumnInfo(name = "allows_bundling") val allowsBundling: Int,
    @ColumnInfo(name = "allows_offline_copy") val allowsOfflineCopy: Int,
    @ColumnInfo(name = "requires_verbatim") val requiresVerbatim: Int,
    @ColumnInfo(name = "requires_attribution") val requiresAttribution: Int,
    @ColumnInfo(name = "attribution_text") val attributionText: String?,
    @ColumnInfo(name = "evidence_url") val evidenceUrl: String?,
    @ColumnInfo(name = "evidence_hash") val evidenceHash: String?,
    @ColumnInfo(name = "reviewed_on") val reviewedOn: String?,
)

@Entity(tableName = "source", primaryKeys = ["key"])
data class SourceRow(
    val key: String,
    val name: String,
    val kind: String,
    @ColumnInfo(name = "publisher_or_translator") val publisherOrTranslator: String?,
    val edition: String?,
    val url: String?,
    @ColumnInfo(name = "retrieved_date") val retrievedDate: String,
    val checksum: String?,
    @ColumnInfo(name = "licence_key") val licenceKey: String,
)

@Entity(tableName = "text_unit", primaryKeys = ["key"])
data class TextUnitRow(
    val key: String,
    val kind: String,
    @ColumnInfo(name = "arabic_text") val arabicText: String,
    @ColumnInfo(name = "arabic_source_key") val arabicSourceKey: String,
    @ColumnInfo(name = "content_hash") val contentHash: String,
    @ColumnInfo(name = "hadith_grade") val hadithGrade: String?,
)

@Entity(
    tableName = "translation",
    primaryKeys = ["unit_key", "locale", "source_key"],
    indices = [Index("unit_key", "locale")],
)
data class TranslationRow(
    @ColumnInfo(name = "unit_key") val unitKey: String,
    val locale: String,
    @ColumnInfo(name = "source_key") val sourceKey: String,
    val text: String,
    val translator: String?,
    val edition: String?,
    val preferred: Int,
)

@Entity(tableName = "reference", primaryKeys = ["key"], indices = [Index("unit_key")])
data class ReferenceRow(
    val key: String,
    @ColumnInfo(name = "unit_key") val unitKey: String,
    val scheme: String,
    val collection: String?,
    val number: String?,
    @ColumnInfo(name = "book_and_chapter") val bookAndChapter: String?,
    @ColumnInfo(name = "citation_text") val citationText: String,
    val url: String?,
)

@Entity(
    tableName = "text_relation",
    primaryKeys = ["from_unit_key", "to_unit_key", "type"],
    indices = [Index("to_unit_key")],
)
data class TextRelationRow(
    @ColumnInfo(name = "from_unit_key") val fromUnitKey: String,
    @ColumnInfo(name = "to_unit_key") val toUnitKey: String,
    val type: String,
)

@Entity(tableName = "collection_title", primaryKeys = ["collection_key", "locale"])
data class CollectionTitleRow(
    @ColumnInfo(name = "collection_key") val collectionKey: String,
    val locale: String,
    val title: String,
)

@Entity(
    tableName = "collection_item",
    primaryKeys = ["collection_key", "position"],
    indices = [Index("unit_key")],
)
data class CollectionItemRow(
    @ColumnInfo(name = "collection_key") val collectionKey: String,
    val position: Int,
    @ColumnInfo(name = "unit_key") val unitKey: String,
    @ColumnInfo(name = "repeat_count") val repeatCount: Int?,
    @ColumnInfo(name = "repeat_min") val repeatMin: Int?,
    @ColumnInfo(name = "repeat_max") val repeatMax: Int?,
    @ColumnInfo(name = "timing_code") val timingCode: String?,
    val optional: Int,
)

@Entity(tableName = "occasion", primaryKeys = ["key"])
data class OccasionRow(
    val key: String,
    @ColumnInfo(name = "parent_key") val parentKey: String?,
    @ColumnInfo(name = "timing_rule_code") val timingRuleCode: String,
    val sort: Int,
)

@Entity(
    tableName = "collection_occasion",
    primaryKeys = ["collection_key", "occasion_key"],
    indices = [Index("occasion_key")],
)
data class CollectionOccasionRow(
    @ColumnInfo(name = "collection_key") val collectionKey: String,
    @ColumnInfo(name = "occasion_key") val occasionKey: String,
)

@Entity(tableName = "context_facet_name", primaryKeys = ["facet_key", "locale"])
data class FacetNameRow(
    @ColumnInfo(name = "facet_key") val facetKey: String,
    val locale: String,
    val name: String,
)

@Entity(tableName = "context_tag", primaryKeys = ["key"], indices = [Index("facet_key")])
data class ContextTagRow(
    val key: String,
    @ColumnInfo(name = "facet_key") val facetKey: String,
    @ColumnInfo(name = "parent_key") val parentKey: String?,
)

@Entity(tableName = "context_tag_name", primaryKeys = ["tag_key", "locale"])
data class TagNameRow(
    @ColumnInfo(name = "tag_key") val tagKey: String,
    val locale: String,
    val name: String,
)

@Entity(tableName = "unit_context", primaryKeys = ["unit_key", "tag_key"], indices = [Index("tag_key")])
data class UnitContextRow(
    @ColumnInfo(name = "unit_key") val unitKey: String,
    @ColumnInfo(name = "tag_key") val tagKey: String,
    val relation: String,
    @ColumnInfo(name = "reference_key") val referenceKey: String?,
)
