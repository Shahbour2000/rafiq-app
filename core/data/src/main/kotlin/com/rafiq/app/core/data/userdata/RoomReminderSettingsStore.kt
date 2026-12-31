package com.rafiq.app.core.data.userdata

import com.rafiq.app.core.domain.prayer.AsrConvention
import com.rafiq.app.core.domain.prayer.CalculationMethod
import com.rafiq.app.core.domain.prayer.HighLatitudeRule
import com.rafiq.app.core.domain.prayer.PrayerSettings
import com.rafiq.app.core.domain.schedule.Cadence

import com.rafiq.app.core.domain.schedule.Prayer
import com.rafiq.app.core.domain.schedule.QuietHours
import com.rafiq.app.core.domain.schedule.ReminderSettingsStore
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime

private const val ROW = "current"

/**
 * Enums are stored by name: renaming one needs a migration. Quiet hours are kept to the minute; the user's
 * corrections as "FAJR=120,ISHA=-60", in seconds.
 */
class RoomReminderSettingsStore(database: UserDatabase, private val clock: () -> Long) : ReminderSettingsStore {
    private val dao = database.reminderSettingsDao()

    override fun prayerSettings(): PrayerSettings? = dao.prayerSettings()?.let { row ->
        PrayerSettings(
            latitude = row.latitude,
            longitude = row.longitude,
            method = CalculationMethod.valueOf(row.method),
            asr = AsrConvention.valueOf(row.asr),
            highLatitude = row.highLatitude?.let(HighLatitudeRule::valueOf),
            adjustments = row.adjustments.split(',').filter { it.isNotEmpty() }.associate {
                val (prayer, seconds) = it.split('=')
                Prayer.valueOf(prayer) to Duration.ofSeconds(seconds.toLong())
            },
        )
    }

    override fun savePrayerSettings(settings: PrayerSettings?) {
        if (settings == null) return dao.clearPrayerSettings(clock())

        dao.putPrayerSettings(
            PrayerSettingsEntity(
                id = ROW,
                latitude = settings.latitude,
                longitude = settings.longitude,
                method = settings.method.name,
                asr = settings.asr.name,
                highLatitude = settings.highLatitude?.name,
                adjustments = settings.adjustments.entries.joinToString(",") { "${it.key.name}=${it.value.seconds}" },
                updatedAt = clock(),
                deletedAt = null,
            ),
        )
    }

    override fun quietHours(): QuietHours? = dao.quietHours()?.toQuietHours()

    override fun lastQuietHours(): QuietHours? = dao.lastQuietHours()?.toQuietHours()

    override fun saveQuietHours(quiet: QuietHours?) {
        if (quiet == null) return dao.clearQuietHours(clock())
        dao.putQuietHours(
            QuietHoursEntity(
                ROW, quiet.start.toSecondOfDay() / 60, quiet.end.toSecondOfDay() / 60, clock(), null,
            ),
        )
    }

    override fun cadence(): Cadence? = dao.cadence()?.let { Cadence(it.level, LocalDate.parse(it.since), it.eased) }

    override fun saveCadence(cadence: Cadence) = dao.putCadence(
        CadenceEntity(ROW, cadence.level, cadence.since.toString(), cadence.eased, clock(), null),

    )

    private fun QuietHoursEntity.toQuietHours() =
        QuietHours(LocalTime.ofSecondOfDay(startMinute * 60L), LocalTime.ofSecondOfDay(endMinute * 60L))
}
