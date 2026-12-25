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
