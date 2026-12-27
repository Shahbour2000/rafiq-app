package com.rafiq.app.core.data.content

import androidx.room.Dao
import androidx.room.Query

/** Read only: content.db is replaced by an app update, never written. */
@Dao
interface ContentDao {
    @Query("SELECT * FROM `collection_title` WHERE `locale` = :language OR `locale` LIKE :language || '-%'")
    fun collectionTitles(language: String): List<CollectionTitleRow>

    @Query("SELECT * FROM `collection_occasion`")
    fun collectionOccasions(): List<CollectionOccasionRow>

    @Query("SELECT * FROM `occasion`")
    fun occasions(): List<OccasionRow>

    @Query("SELECT * FROM `collection_item` WHERE `collection_key` = :collectionKey ORDER BY `position`")
    fun items(collectionKey: String): List<CollectionItemRow>

    @Query("SELECT * FROM `text_unit` WHERE `key` IN (:unitKeys)")
    fun units(unitKeys: List<String>): List<TextUnitRow>

    @Query("SELECT * FROM `reference` WHERE `unit_key` IN (:unitKeys)")
    fun references(unitKeys: List<String>): List<ReferenceRow>

    @Query(
        "SELECT * FROM `translation` WHERE `unit_key` IN (:unitKeys) AND `preferred` = 1 " +
            "AND (`locale` = :language OR `locale` LIKE :language || '-%') ORDER BY `locale`",
    )
    fun translations(unitKeys: List<String>, language: String): List<TranslationRow>

    @Query("SELECT * FROM `source` WHERE `key` IN (:sourceKeys)")
    fun sources(sourceKeys: List<String>): List<SourceRow>

    @Query("SELECT * FROM `licence` WHERE `requires_attribution` = 1")
    fun attributedLicences(): List<LicenceRow>

    @Query("SELECT * FROM `unit_context`")
    fun unitContexts(): List<UnitContextRow>

    @Query("SELECT * FROM `text_relation` WHERE `type` IN ('variant_of', 'excerpt_of')")
    fun sameText(): List<TextRelationRow>

    @Query("SELECT * FROM `context_tag`")
    fun tags(): List<ContextTagRow>

    @Query("SELECT * FROM `context_tag_name` WHERE `locale` = :language OR `locale` LIKE :language || '-%'")
    fun tagNames(language: String): List<TagNameRow>

    @Query("SELECT * FROM `context_facet_name` WHERE `locale` = :language OR `locale` LIKE :language || '-%'")
    fun facetNames(language: String): List<FacetNameRow>
}
