# Handover source: the tasbeeh counter's domain layer (already reviewed)

These five files are the reviewed domain layer of the tasbeeh counter. Copy them unchanged into your patch; write the screen and the controller yourself to the owner's decision (one screen, one large number, one button, nothing else).

## core/domain/src/main/kotlin/com/rafiq/app/core/domain/userdata/UserSchema.kt

```kotlin
package com.rafiq.app.core.domain.userdata

/** Retention classes of plan 13.2. */
enum class RetentionClass {
    /** Routine detail: 90 days, then folded. */
    A1,

    /** Long-term learned summaries. */
    A2,

    /** The user's own state, settings and consent: kept until he changes or deletes it. */
    B,

    /** Working data. */
    W,
}

data class UserTable(val name: String, val retention: RetentionClass, val createSql: String)

/**
 * The single registry of user.db tables (plan 13.2). A table cannot be declared without a class, and the store
 * creates exactly these tables. A later retention job may act only on A1 and W entries.
 */
object UserSchema {
    const val VERSION = 1

    val counter = UserTable(
        "tasbeeh_counter",
        RetentionClass.B,
        """
        CREATE TABLE tasbeeh_counter (
            id TEXT NOT NULL PRIMARY KEY,
            dhikr_key TEXT NOT NULL UNIQUE,
            count INTEGER NOT NULL,
            target INTEGER,
            updated_at INTEGER NOT NULL,
            deleted_at INTEGER
        )
        """.trimIndent(),
    )

    val selection = UserTable(
        "tasbeeh_selection",
        RetentionClass.B,
        """
        CREATE TABLE tasbeeh_selection (
            id TEXT NOT NULL PRIMARY KEY,
            dhikr_key TEXT NOT NULL,
            updated_at INTEGER NOT NULL,
            deleted_at INTEGER
        )
        """.trimIndent(),
    )

    val session = UserTable(
        "tasbeeh_session",
        RetentionClass.A1,
        """
        CREATE TABLE tasbeeh_session (
            id TEXT NOT NULL PRIMARY KEY,
            dhikr_key TEXT NOT NULL,
            started_at INTEGER NOT NULL,
            last_tap_at INTEGER NOT NULL,
            ended_at INTEGER,
            taps INTEGER NOT NULL,
            updated_at INTEGER NOT NULL,
            deleted_at INTEGER
        )
        """.trimIndent(),
    )

    val completion = UserTable(
        "completion",
        RetentionClass.A1,
        """
        CREATE TABLE completion (
            id TEXT NOT NULL PRIMARY KEY,
            dhikr_key TEXT NOT NULL,
            session_id TEXT NOT NULL,
            target INTEGER NOT NULL,
            reached_at INTEGER NOT NULL,
            updated_at INTEGER NOT NULL,
            deleted_at INTEGER
        )
        """.trimIndent(),
    )

    val tables = listOf(counter, selection, session, completion)
}
```

## core/domain/src/main/kotlin/com/rafiq/app/core/domain/tasbeeh/TasbeehCounter.kt

```kotlin
package com.rafiq.app.core.domain.tasbeeh

/**
 * The counter in memory, and the source of truth while the app runs. Every change is immediate; [pending]
 * describes what the store does not have yet. Not thread safe: call it from one thread.
 */
class TasbeehCounter(
    stored: TasbeehSnapshot,
    private val clock: () -> Long,
    private val newId: () -> String,
) {
    private class Change<T>(val row: T, val revision: Long)

    private val counters = stored.counters.toMutableMap()
    private var session = stored.openSession
    private var revision = 0L

    private val changedCounters = mutableMapOf<String, Change<CounterState>>()
    private val changedSessions = mutableMapOf<String, Change<TasbeehSession>>()
    private val newCompletions = mutableMapOf<String, Change<Completion>>()
    private var changedSelection: Change<String>? = null

    var selectedKey: String = stored.selectedKey
        private set

    val count: Long get() = counters[selectedKey]?.count ?: 0L
    val target: Int? get() = counters[selectedKey]?.target
    val targetReached: Boolean get() = target?.let { count >= it } ?: false

    fun tap() {
        val now = clock()
        revision++
        val current = sessionForTap(now)
        val updated = current.copy(lastTapAt = now, taps = current.taps + 1)
        keep(updated)

        val before = counterFor(selectedKey)
        val after = before.copy(count = before.count + 1, updatedAt = now)
        keep(after)

        val goal = after.target
        if (goal != null && after.count == goal.toLong()) {
            val id = newId()
            newCompletions[id] = Change(Completion(id, selectedKey, updated.id, goal, now), revision)
        }
    }

    fun select(dhikrKey: String) {
        if (dhikrKey == selectedKey) return
        revision++
        endSession()
        selectedKey = dhikrKey
        changedSelection = Change(dhikrKey, revision)
    }

    /** Null removes the target. A value outside [TargetInput.RANGE] is ignored. */
    fun setTarget(target: Int?) {
        if (target != null && target !in TargetInput.RANGE) return
        if (target == this.target) return
        revision++
        keep(counterFor(selectedKey).copy(target = target, updatedAt = clock()))
    }

    /** Sets the selected count to zero. History already recorded stays as it was. */
    fun reset() {
        if (count == 0L) return
        revision++
        endSession()
        keep(counterFor(selectedKey).copy(count = 0, updatedAt = clock()))
    }

    fun pending(): TasbeehBatch? {
        if (changedSelection == null && changedCounters.isEmpty() &&
            changedSessions.isEmpty() && newCompletions.isEmpty()
        ) {
            return null
        }
        return TasbeehBatch(
            revision = revision,
            savedAt = clock(),
            selectedKey = changedSelection?.row,
            counters = changedCounters.values.map { it.row },
            sessions = changedSessions.values.map { it.row },
            completions = newCompletions.values.map { it.row },
        )
    }

    /** Forgets the changes that [batch] carried. Anything changed after it was taken stays pending. */
    fun markSaved(batch: TasbeehBatch) {
        changedCounters.values.removeAll { it.revision <= batch.revision }
        changedSessions.values.removeAll { it.revision <= batch.revision }
        newCompletions.values.removeAll { it.revision <= batch.revision }
        changedSelection?.let { if (it.revision <= batch.revision) changedSelection = null }
    }

    private fun counterFor(dhikrKey: String): CounterState =
        counters[dhikrKey] ?: CounterState(newId(), dhikrKey, count = 0, target = null, updatedAt = clock())

    private fun sessionForTap(now: Long): TasbeehSession {
        val open = session
        if (open != null && open.dhikrKey == selectedKey && now - open.lastTapAt <= SESSION_IDLE_MILLIS) return open
        endSession()
        return TasbeehSession(newId(), selectedKey, startedAt = now, lastTapAt = now, endedAt = null, taps = 0)
    }

    private fun endSession() {
        val open = session ?: return
        keep(open.copy(endedAt = open.lastTapAt))
        session = null
    }

    private fun keep(state: CounterState) {
        counters[state.dhikrKey] = state
        changedCounters[state.dhikrKey] = Change(state, revision)
    }

    private fun keep(updated: TasbeehSession) {
        if (updated.endedAt == null) session = updated
        changedSessions[updated.id] = Change(updated, revision)
    }

    companion object {
        /** A pause longer than this starts a new session. A proposed default, open to tuning. */
        const val SESSION_IDLE_MILLIS = 10 * 60_000L
    }
}
```

## core/domain/src/main/kotlin/com/rafiq/app/core/domain/tasbeeh/TasbeehRecords.kt

```kotlin
package com.rafiq.app.core.domain.tasbeeh

/** The counter of one dhikr. [dhikrKey] is a stable content key (plan 8); [id] is the row's UUID. */
data class CounterState(
    val id: String,
    val dhikrKey: String,
    val count: Long,
    val target: Int?,
    val updatedAt: Long,
)

/** A run of taps on one dhikr. [endedAt] is null while further taps may still join it. */
data class TasbeehSession(
    val id: String,
    val dhikrKey: String,
    val startedAt: Long,
    val lastTapAt: Long,
    val endedAt: Long?,
    val taps: Long,
)

/** One time a count reached its target. */
data class Completion(
    val id: String,
    val dhikrKey: String,
    val sessionId: String,
    val target: Int,
    val reachedAt: Long,
)

/** What the store holds at the moment the counter is opened. */
data class TasbeehSnapshot(
    val selectedKey: String,
    val counters: Map<String, CounterState> = emptyMap(),
    val openSession: TasbeehSession? = null,
)

/**
 * Rows changed since the last successful save. Every row carries its full value and is written by its key, so
 * writing the same batch twice changes nothing. [revision] tells the counter how far the store has got.
 */
data class TasbeehBatch(
    val revision: Long,
    val savedAt: Long,
    val selectedKey: String?,
    val counters: List<CounterState>,
    val sessions: List<TasbeehSession>,
    val completions: List<Completion>,
)

/** Persistence of the counter. Calls may throw; the caller keeps the batch and tries again. */
interface TasbeehStore {
    /** Returns the stored state, with [defaultKey] selected when nothing was ever chosen. */
    fun load(defaultKey: String): TasbeehSnapshot

    /** Writes the whole batch or nothing. */
    fun save(batch: TasbeehBatch)
}
```

## core/domain/src/main/kotlin/com/rafiq/app/core/domain/tasbeeh/SaveTiming.kt

```kotlin
package com.rafiq.app.core.domain.tasbeeh

/**
 * When to write (plan section 4: after a short pause or when the screen closes). The upper bound exists because
 * steady tapping faster than the pause would otherwise never be written. Both numbers are proposed defaults.
 */
object SaveTiming {
    const val PAUSE_MILLIS = 600L
    const val MAX_WAIT_MILLIS = 3_000L

    /** How long to wait before writing, given when the oldest unsaved change was made. */
    fun delayMillis(dirtySince: Long, now: Long): Long =
        minOf(PAUSE_MILLIS, dirtySince + MAX_WAIT_MILLIS - now).coerceAtLeast(0)
}
```

## core/domain/src/main/kotlin/com/rafiq/app/core/domain/tasbeeh/TargetInput.kt

```kotlin
package com.rafiq.app.core.domain.tasbeeh

import com.rafiq.app.core.domain.localizeDigits

/** What the user typed into the target field. The app proposes no numbers of its own. */
sealed interface TargetInput {
    data class Value(val target: Int?) : TargetInput
    data object Invalid : TargetInput

    companion object {
        val RANGE = 1..100_000

        fun parse(text: String): TargetInput {
            val digits = localizeDigits(text.trim(), "en")
            if (digits.isEmpty()) return Value(null)
            val number = digits.toIntOrNull()
            return if (number != null && number in RANGE) Value(number) else Invalid
        }
    }
}
```
