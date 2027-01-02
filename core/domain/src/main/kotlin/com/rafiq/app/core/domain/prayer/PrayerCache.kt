package com.rafiq.app.core.domain.prayer

import com.rafiq.app.core.domain.schedule.Prayer
import com.rafiq.app.core.domain.schedule.PrayerTimes
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** One day's times, the user's corrections included. A prayer that cannot be given is left out. */
data class PrayerDay(val date: LocalDate, val times: Map<Prayer, Instant>)

/** Where the days computed ahead are kept. Blocking calls; keep them off the main thread. */
interface PrayerTimesStore {
    /** The kept days; empty when there are none, or when they were computed from something other than [basis]. */
    fun days(basis: String): List<PrayerDay>

    /** Replaces everything kept. */
    fun replace(basis: String, days: List<PrayerDay>)

    fun clear()
}

private const val DAYS_AHEAD = 30L

/** A wake reads back over the days just past, for what is still unanswered. */
private const val DAYS_BEHIND = 4L

/**
 * The prayer times as plan 18 keeps them: the 30 days from [today] are computed once and read from [store] after
 * that. They are written again when a day of them is missing, which is the first question of a new day, or when
 * the settings or the time zone are not the ones they came from. Built anew for each such question.
 */
class CachedPrayerTimes(
    settings: PrayerSettings,
    zone: ZoneId,
    private val today: LocalDate,
    private val store: PrayerTimesStore,
    calculator: PrayerCalculator,
) : PrayerTimes {
    private val computed: (LocalDate) -> Map<Prayer, Instant> = { correctedTimes(settings, it, zone, calculator) }
    private val basis = basisOf(settings, zone)
    private val days: MutableMap<LocalDate, Map<Prayer, Instant>> by lazy { load() }

    override fun timeOf(date: LocalDate, prayer: Prayer): Instant? =
        days.getOrPut(date) { computed(date) }[prayer]

    /** Writes the days if they are not kept yet (plan 18: at app start). */
    fun refresh() {
        days
    }

    private fun load(): MutableMap<LocalDate, Map<Prayer, Instant>> {
        val kept = store.days(basis).associate { it.date to it.times }
        if ((0L until DAYS_AHEAD).all { today.plusDays(it) in kept }) return kept.toMutableMap()

        val fresh = (-DAYS_BEHIND until DAYS_AHEAD).map { today.plusDays(it) }.map { PrayerDay(it, computed(it)) }
        store.replace(basis, fresh)
        return fresh.associateTo(mutableMapOf()) { it.date to it.times }
    }
}

/** Everything the times depend on, as one line. */
private fun basisOf(settings: PrayerSettings, zone: ZoneId): String = with(settings) {
    val corrections = adjustments.toSortedMap().entries.joinToString(",") { "${it.key}=${it.value.seconds}" }
    listOf(zone.id, latitude, longitude, method, asr, highLatitude, corrections).joinToString("|")
}
