package com.rafiq.app.core.data.userdata

import android.content.Context
import com.rafiq.app.core.domain.tasbeeh.CounterState
import com.rafiq.app.core.domain.tasbeeh.TasbeehBatch
import com.rafiq.app.core.domain.tasbeeh.TasbeehSession
import com.rafiq.app.core.domain.tasbeeh.TasbeehSnapshot
import com.rafiq.app.core.domain.tasbeeh.TasbeehStore
import java.util.UUID

/** Opens the store on user.db. The return type keeps Room out of everything above the data module. */
fun openTasbeehStore(context: Context): TasbeehStore {
    val appContext = context.applicationContext
    // Opened by the first load or save, which runs off the main thread.
    return RoomTasbeehStore(lazy { sharedUserDatabase(appContext) })
}

/** Blocking calls: Room refuses them on the main thread, so the caller runs them on its own. */
class RoomTasbeehStore(source: Lazy<UserDatabase>) : TasbeehStore {
    constructor(database: UserDatabase) : this(lazyOf(database))

    private val database by source
    private val dao get() = database.tasbeehDao()

    override fun load(defaultKey: String): TasbeehSnapshot {
        val selected = dao.selection()?.dhikrKey ?: defaultKey
        return TasbeehSnapshot(
            selectedKey = selected,
            counters = dao.counters().associate {
                it.dhikrKey to CounterState(it.id, it.dhikrKey, it.count, it.target, it.updatedAt)
            },
            openSession = dao.openSession(selected)?.let {
                TasbeehSession(it.id, it.dhikrKey, it.startedAt, it.lastTapAt, it.endedAt, it.taps)
            },
        )
    }

    override fun save(batch: TasbeehBatch) {
        database.runInTransaction {
            dao.putCounters(
                batch.counters.map { CounterEntity(it.id, it.dhikrKey, it.count, it.target, it.updatedAt, null) },
            )
            dao.putSessions(
                batch.sessions.map {
                    SessionEntity(
                        it.id, it.dhikrKey, it.startedAt, it.lastTapAt, it.endedAt, it.taps, batch.savedAt, null,
                    )
                },
            )
            dao.putCompletions(
                batch.completions.map {
                    CompletionEntity(it.id, it.dhikrKey, it.sessionId, it.target, it.reachedAt, batch.savedAt, null)
                },
            )
            batch.selectedKey?.let { key ->
                // One row holds the choice; its id is created once and then reused.
                val id = dao.selection()?.id ?: UUID.randomUUID().toString()
                dao.putSelection(SelectionEntity(id, key, batch.savedAt, null))
            }
        }
    }
}
