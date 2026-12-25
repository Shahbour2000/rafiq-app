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
