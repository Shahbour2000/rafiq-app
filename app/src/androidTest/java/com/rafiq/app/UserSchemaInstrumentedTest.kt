package com.rafiq.app

import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.rafiq.app.core.data.userdata.UserDatabase
import com.rafiq.app.core.domain.userdata.UserSchema
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/** The Room entities and UserSchema declare the same tables; this fails when one changes without the other. */
@RunWith(AndroidJUnit4::class)
class UserSchemaInstrumentedTest {

    private fun <T> Cursor.rows(read: Cursor.() -> T): List<T> = use {
        buildList { while (moveToNext()) add(read()) }
    }

    private fun Cursor.text(column: String): String = getString(getColumnIndexOrThrow(column))

    /** Columns (name, type, not null, part of the key) and the column lists of the unique constraints. */
    private fun shape(table: String, query: (String) -> Cursor): Pair<Set<List<String>>, Set<List<String>>> {
        val columns = query("PRAGMA table_info($table)")
            .rows { listOf(text("name"), text("type"), text("notnull"), text("pk")) }
            .toSet()
        val unique = query("PRAGMA index_list($table)")
            .rows { Triple(text("name"), text("unique"), text("origin")) }
            .filter { (_, isUnique, origin) -> isUnique == "1" && origin != "pk" }
            .map { (name, _, _) -> query("PRAGMA index_info($name)").rows { text("name") } }
            .toSet()
        return columns to unique
    }

    @Test
    fun roomCreatesExactlyTheDeclaredTables() {
        val room = Room.inMemoryDatabaseBuilder(
            InstrumentationRegistry.getInstrumentation().targetContext,
            UserDatabase::class.java,
        ).build()
        val declared = SQLiteDatabase.create(null)
        try {
            UserSchema.tables.forEach { declared.execSQL(it.createSql) }
            val actual = room.openHelper.writableDatabase
            val names = actual.query("SELECT name FROM sqlite_master WHERE type = 'table'")
                .rows { text("name") }
                .filterNot { it == "room_master_table" || it == "android_metadata" || it.startsWith("sqlite_") }
            assertEquals(UserSchema.tables.map { it.name }.toSet(), names.toSet())
            UserSchema.tables.forEach { table ->
                assertEquals(
                    table.name,
                    shape(table.name) { declared.rawQuery(it, null) },
                    shape(table.name) { actual.query(it) },
                )
            }
        } finally {
            declared.close()
            room.close()
        }
    }
}
