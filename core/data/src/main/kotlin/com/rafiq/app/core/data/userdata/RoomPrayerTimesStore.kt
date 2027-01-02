package com.rafiq.app.core.data.userdata

import com.rafiq.app.core.domain.prayer.PrayerDay
import com.rafiq.app.core.domain.prayer.PrayerTimesStore
import com.rafiq.app.core.domain.schedule.Prayer
import java.time.Instant
import java.time.LocalDate

/** One row a day, the date as its id; times in epoch milliseconds, null for a prayer that cannot be given. */
class RoomPrayerTimesStore(database: UserDatabase, private val clock: () -> Long) : PrayerTimesStore {
    private val dao = database.prayerTimesDao()

    override fun days(basis: String): List<PrayerDay> = dao.days(basis).map { row ->
        val times = listOf(
            Prayer.FAJR to row.fajr,
            Prayer.DHUHR to row.dhuhr,
            Prayer.ASR to row.asr,
            Prayer.MAGHRIB to row.maghrib,
            Prayer.ISHA to row.isha,
        )
        PrayerDay(
            LocalDate.parse(row.id),
            times.mapNotNull { (prayer, at) -> at?.let { prayer to Instant.ofEpochMilli(it) } }.toMap(),
        )
    }

    override fun replace(basis: String, days: List<PrayerDay>) {
        val now = clock()
        dao.replace(
            days.map { day ->
                fun at(prayer: Prayer) = day.times[prayer]?.toEpochMilli()
                PrayerDayEntity(
                    id = day.date.toString(),
                    basis = basis,
                    fajr = at(Prayer.FAJR),
                    dhuhr = at(Prayer.DHUHR),
                    asr = at(Prayer.ASR),
                    maghrib = at(Prayer.MAGHRIB),
                    isha = at(Prayer.ISHA),
                    updatedAt = now,
                    deletedAt = null,
                )
            },
        )
    }

    override fun clear() = dao.clear()
}
