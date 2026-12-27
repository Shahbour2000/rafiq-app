package com.rafiq.app.core.data.content

import androidx.room.Database
import androidx.room.RoomDatabase

/**
 * content.db (plan 9). The version is the layout version the build tool writes as `user_version`. No schema is
 * exported: the file is replaced, never migrated.
 */
@Database(
    entities = [
        LicenceRow::class,
        SourceRow::class,
        TextUnitRow::class,
        TranslationRow::class,
        ReferenceRow::class,
        TextRelationRow::class,
        CollectionTitleRow::class,
        CollectionItemRow::class,
        OccasionRow::class,
        CollectionOccasionRow::class,
        FacetNameRow::class,
        ContextTagRow::class,
        TagNameRow::class,
        UnitContextRow::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class ContentDatabase : RoomDatabase() {
    abstract fun contentDao(): ContentDao
}
